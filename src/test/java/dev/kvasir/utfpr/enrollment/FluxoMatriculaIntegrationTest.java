package dev.kvasir.utfpr.enrollment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.rabbitmq.RabbitMQContainer;

/**
 * Teste de integração do fluxo completo contra um RabbitMQ REAL (container):
 * {@code POST /matriculas → exchange → fila de solicitações → SolicitacaoConsumer
 * → exchange → fila de resultado → ResultadoConsumer → console}.
 *
 * <p>No CloudAMQP a exchange e as filas já existem (criadas pelo professor). Aqui o
 * container começa vazio, então {@link InfraDoProfessor} as declara, somente no teste,
 * reproduzindo esse cenário. O código de produção continua sem declarar nada.</p>
 *
 * <p>As verificações usam o JSON bruto das mensagens (não os DTOs), para provar o
 * contrato de formato exigido pelo enunciado. Sem Docker/Podman disponível, a classe
 * é ignorada ({@code disabledWithoutDocker}).</p>
 *
 * @author Carlos Kvasir Lima
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FluxoMatriculaIntegrationTest {

	/** Fila extra, ligada à routing key das solicitações, que guarda uma cópia de cada mensagem. */
	static final String ESPIAO_SOLICITADAS = "teste.espiao.solicitadas";

	/** Fila extra, ligada à routing key dos resultados, que guarda uma cópia de cada resultado. */
	static final String ESPIAO_RESULTADO = "teste.espiao.resultado";

	/** RabbitMQ real, descartado ao fim da classe. */
	@Container
	static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4-management");

	/** Aponta a aplicação para o container (substitui a URL do CloudAMQP). */
	@DynamicPropertySource
	static void configurarBroker(DynamicPropertyRegistry registry) {
		registry.add("spring.rabbitmq.addresses",
				() -> "amqp://guest:guest@" + RABBIT.getHost() + ":" + RABBIT.getAmqpPort());
	}

	/**
	 * Declara exchange, filas e bindings que, em produção, o professor já criou no
	 * CloudAMQP. Os nomes vêm do mesmo {@code application.yml} usado pela aplicação.
	 * As filas "espiãs" recebem cópia das mensagens para inspecionarmos o JSON.
	 */
	@TestConfiguration
	static class InfraDoProfessor {

		@Bean
		DirectExchange exchange(@Value("${app.rabbitmq.exchange}") String nome) {
			return new DirectExchange(nome);
		}

		@Bean
		Queue filaSolicitadas(@Value("${app.rabbitmq.queues.solicitadas}") String nome) {
			return new Queue(nome);
		}

		@Bean
		Queue filaResultado(@Value("${app.rabbitmq.queues.resultado}") String nome) {
			return new Queue(nome);
		}

		@Bean
		Queue espiaoSolicitadas() {
			return new Queue(ESPIAO_SOLICITADAS);
		}

		@Bean
		Queue espiaoResultado() {
			return new Queue(ESPIAO_RESULTADO);
		}

		@Bean
		Binding bindSolicitadas(DirectExchange exchange, Queue filaSolicitadas,
				@Value("${app.rabbitmq.routing-keys.solicitadas}") String chave) {
			return BindingBuilder.bind(filaSolicitadas).to(exchange).with(chave);
		}

		@Bean
		Binding bindResultado(DirectExchange exchange, Queue filaResultado,
				@Value("${app.rabbitmq.routing-keys.resultado}") String chave) {
			return BindingBuilder.bind(filaResultado).to(exchange).with(chave);
		}

		@Bean
		Binding bindEspiaoSolicitadas(DirectExchange exchange, Queue espiaoSolicitadas,
				@Value("${app.rabbitmq.routing-keys.solicitadas}") String chave) {
			return BindingBuilder.bind(espiaoSolicitadas).to(exchange).with(chave);
		}

		@Bean
		Binding bindEspiaoResultado(DirectExchange exchange, Queue espiaoResultado,
				@Value("${app.rabbitmq.routing-keys.resultado}") String chave) {
			return BindingBuilder.bind(espiaoResultado).to(exchange).with(chave);
		}
	}

	/** Porta HTTP sorteada para a aplicação neste teste. */
	@LocalServerPort
	int porta;

	@Autowired
	RabbitTemplate rabbitTemplate;

	private final ByteArrayOutputStream console = new ByteArrayOutputStream();
	private PrintStream consoleOriginal;

	/** Limpa as filas espiãs e passa a capturar o console (o ResultadoConsumer usa System.out). */
	@BeforeEach
	void prepararEntrada() {
		rabbitTemplate.execute(canal -> {
			canal.queuePurge(ESPIAO_SOLICITADAS);
			canal.queuePurge(ESPIAO_RESULTADO);
			return null;
		});
		consoleOriginal = System.out;
		System.setOut(new PrintStream(console, true, StandardCharsets.UTF_8));
	}

	/** Restaura o console original. */
	@AfterEach
	void restaurarConsole() {
		System.setOut(consoleOriginal);
	}

	private ResponseEntity<String> postar(String json) {
		return RestClient.create("http://localhost:" + porta).post()
				.uri("/matriculas")
				.contentType(MediaType.APPLICATION_JSON)
				.body(json)
				.retrieve()
				.toEntity(String.class);
	}

	private String consoleCapturado() {
		return console.toString(StandardCharsets.UTF_8);
	}

	/** Lê (com espera) a próxima mensagem de uma fila espiã e devolve o corpo como texto. */
	private String proximoCorpo(String fila) {
		Message mensagem = rabbitTemplate.receive(fila, Duration.ofSeconds(10).toMillis());
		assertThat(mensagem).as("mensagem na fila %s", fila).isNotNull();
		return new String(mensagem.getBody(), StandardCharsets.UTF_8);
	}

	@Test
	void solicitacaoValidaPercorreOFluxoEImprimeSucesso() {
		ResponseEntity<String> resposta = postar("""
				{"ra":"25544682","nome":"Carlos Kvasir Lima","curso":"Engenharia de Software"}""");

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
		assertThat(resposta.getBody()).isEqualTo("Solicitação de matrícula enviada para processamento.");

		// 1) a solicitação chegou ao broker como JSON, com os campos enviados
		assertThat(proximoCorpo(ESPIAO_SOLICITADAS))
				.contains("\"ra\":\"25544682\"", "\"nome\":\"Carlos Kvasir Lima\"",
						"\"curso\":\"Engenharia de Software\"");

		// 2) o resultado foi publicado como JSON, com status SUCESSO
		assertThat(proximoCorpo(ESPIAO_RESULTADO))
				.contains("\"ra\":\"25544682\"", "\"nome\":\"Carlos Kvasir Lima\"",
						"\"curso\":\"Engenharia de Software\"", "\"status\":\"SUCESSO\"");

		// 3) o ResultadoConsumer imprimiu a frase exata do enunciado
		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertThat(consoleCapturado())
				.contains("Matrícula do aluno Carlos Kvasir Lima (RA: 25544682) processada com status SUCESSO."
						+ System.lineSeparator()));
	}

	@Test
	void campoEmBrancoPercorreOFluxoEImprimeFalha() {
		ResponseEntity<String> resposta = postar("""
				{"ra":"25544682","nome":"Carlos Kvasir Lima","curso":""}""");

		// a API aceita; quem valida é o consumidor (exigência do enunciado)
		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

		assertThat(proximoCorpo(ESPIAO_RESULTADO))
				.contains("\"nome\":\"Carlos Kvasir Lima\"", "\"status\":\"FALHA\"");

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertThat(consoleCapturado())
				.contains("Matrícula do aluno Carlos Kvasir Lima (RA: 25544682) processada com status FALHA."
						+ System.lineSeparator()));
	}

	@Test
	void campoOmitidoGeraFalha() {
		postar("""
				{"ra":"25544682","nome":"Carlos Kvasir Lima"}""");

		assertThat(proximoCorpo(ESPIAO_RESULTADO)).contains("\"status\":\"FALHA\"");
	}
}
