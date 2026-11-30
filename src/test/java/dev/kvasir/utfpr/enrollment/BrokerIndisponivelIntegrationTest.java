package dev.kvasir.utfpr.enrollment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/**
 * Teste de integração com a aplicação completa e SEM broker: a porta do RabbitMQ
 * está fechada, então o {@code RabbitTemplate} real falha ao conectar. Prova que o
 * cliente recebe 503 (e não um 500 genérico) e que nada do endereço do broker vaza
 * na resposta.
 *
 * <p>Não precisa de Docker: a "indisponibilidade" é uma porta sem ninguém ouvindo.</p>
 *
 * @author Carlos Kvasir Lima
 */
@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = {
				// porta 1: ninguém escuta, a conexão é recusada imediatamente
				"spring.rabbitmq.addresses=amqp://usuario:senha-secreta@localhost:1",
				"spring.rabbitmq.connection-timeout=1s",
				// sem listeners, para o teste não ficar tentando reconectar em segundo plano
				"spring.rabbitmq.listener.simple.auto-startup=false"
		})
class BrokerIndisponivelIntegrationTest {

	/** Porta HTTP sorteada para a aplicação neste teste. */
	@LocalServerPort
	int porta;

	@Test
	void brokerForaDoArRetorna503SemVazarDetalhesInternos() {
		ResponseEntity<String> resposta = RestClient.create("http://localhost:" + porta).post()
				.uri("/matriculas")
				.contentType(MediaType.APPLICATION_JSON)
				.body("""
						{"ra":"25544682","nome":"Carlos Kvasir Lima","curso":"Engenharia de Software"}""")
				.retrieve()
				// aceita qualquer status, para inspecionarmos a resposta de erro em vez de lançar exceção
				.onStatus(status -> true, (requisicao, resp) -> { })
				.toEntity(String.class);

		assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
		assertThat(resposta.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();
		assertThat(resposta.getBody())
				.contains("Serviço indisponível")
				// nada do endereço, usuário ou senha do broker pode aparecer
				.doesNotContain("localhost", "senha-secreta", "usuario", "amqp", "Connection refused");
	}
}
