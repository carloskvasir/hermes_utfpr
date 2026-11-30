package dev.kvasir.utfpr.enrollment.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.kvasir.utfpr.enrollment.dto.SolicitacaoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.producer.MatriculaProducer;
import java.net.ConnectException;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Teste da camada web de {@link MatriculaController} (junto com o
 * {@code ApiExceptionHandler}), sem subir o RabbitMQ: o {@link MatriculaProducer}
 * é substituído por um mock.
 *
 * @author Carlos Kvasir Lima
 */
@WebMvcTest(MatriculaController.class)
class MatriculaControllerTest {

	/** Segredo simulado que pode aparecer na mensagem de uma exceção do driver AMQP. */
	private static final String URL_COM_SENHA = "amqps://usuario:senha-secreta@broker.exemplo.com:5671/vhost";

	/** JSON válido de uma solicitação de matrícula. */
	private static final String JSON_VALIDO =
			"{\"ra\":\"25544682\",\"nome\":\"Carlos Kvasir Lima\",\"curso\":\"Engenharia de Software\"}";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private MatriculaProducer matriculaProducer;

	/** Caminho feliz: producer OK devolve 202 com o texto original, inalterado. */
	@Test
	void producerOkRetorna202ComMensagemDeConfirmacao() throws Exception {
		mockMvc.perform(post("/matriculas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
				.andExpect(status().isAccepted())
				.andExpect(content().string("Solicitação de matrícula enviada para processamento."));

		verify(matriculaProducer).enviarSolicitacao(any(SolicitacaoMatriculaDTO.class));
	}

	/** Broker fora do ar: 503 com mensagem clara, sem vazar a causa interna nem a URL com senha. */
	@Test
	void brokerIndisponivelRetorna503SemVazarDetalhesInternos() throws Exception {
		doThrow(new AmqpConnectException(new ConnectException("Connection refused: " + URL_COM_SENHA)))
				.when(matriculaProducer).enviarSolicitacao(any(SolicitacaoMatriculaDTO.class));

		mockMvc.perform(post("/matriculas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.status").value(503))
				.andExpect(jsonPath("$.detail").value(containsString("indisponível")))
				.andExpect(content().string(not(containsString("senha-secreta"))))
				.andExpect(content().string(not(containsString("amqps"))))
				.andExpect(content().string(not(containsString("Connection refused"))));
	}

	/** A validação é do consumidor: campos em branco continuam sendo aceitos (202) e enviados. */
	@Test
	void camposEmBrancoAindaRetornam202EChamamOProducer() throws Exception {
		mockMvc.perform(post("/matriculas")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"ra\":\"\",\"nome\":\"  \",\"curso\":\"\"}"))
				.andExpect(status().isAccepted())
				.andExpect(content().string("Solicitação de matrícula enviada para processamento."));

		verify(matriculaProducer).enviarSolicitacao(any(SolicitacaoMatriculaDTO.class));
	}
}
