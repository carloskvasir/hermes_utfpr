package dev.kvasir.utfpr.enrollment.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

/**
 * Teste de contrato JSON do {@link ResultadoMatriculaDTO}.
 *
 * <p>Usa o mesmo conversor configurado em {@code RabbitConfig}
 * ({@link JacksonJsonMessageConverter}) para garantir que o corpo da mensagem
 * publicada no RabbitMQ continue com {@code "status":"SUCESSO"} ou
 * {@code "status":"FALHA"}, como exige o enunciado.</p>
 *
 * @author Carlos Kvasir Lima
 */
class ResultadoMatriculaJsonContratoTest {

	/** Conversor idêntico ao bean de {@code RabbitConfig}. */
	private final MessageConverter conversor = new JacksonJsonMessageConverter();

	/** Serializa o DTO e devolve o corpo da mensagem como texto JSON. */
	private String serializar(ResultadoMatriculaDTO dto) {
		Message mensagem = conversor.toMessage(dto, new MessageProperties());
		return new String(mensagem.getBody(), StandardCharsets.UTF_8);
	}

	/**
	 * Desserializa um JSON para {@link ResultadoMatriculaDTO}, como faz o listener:
	 * o {@code @RabbitListener} informa o tipo do parâmetro do método (tipo inferido),
	 * sem depender do cabeçalho {@code __TypeId__} enviado por quem publicou.
	 */
	private ResultadoMatriculaDTO desserializar(String json) {
		MessageProperties props = new MessageProperties();
		props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
		props.setInferredArgumentType(ResultadoMatriculaDTO.class);
		return (ResultadoMatriculaDTO) conversor.fromMessage(new Message(json.getBytes(StandardCharsets.UTF_8), props));
	}

	@Test
	void serializaStatusSucessoComoTexto() {
		String json = serializar(new ResultadoMatriculaDTO("25544682", "Carlos Kvasir Lima", "Engenharia de Software", StatusMatricula.SUCESSO));
		assertTrue(json.contains("\"status\":\"SUCESSO\""), json);
	}

	@Test
	void serializaStatusFalhaComoTexto() {
		String json = serializar(new ResultadoMatriculaDTO("25544682", "Carlos Kvasir Lima", "", StatusMatricula.FALHA));
		assertTrue(json.contains("\"status\":\"FALHA\""), json);
	}

	@Test
	void desserializaStatusFalha() {
		ResultadoMatriculaDTO dto = desserializar(
				"{\"ra\":\"25544682\",\"nome\":\"Carlos Kvasir Lima\",\"curso\":\"\",\"status\":\"FALHA\"}");
		assertEquals(StatusMatricula.FALHA, dto.getStatus());
		assertEquals("25544682", dto.getRa());
	}

	@Test
	void idaEVoltaPreservaOsDados() {
		ResultadoMatriculaDTO original = new ResultadoMatriculaDTO("25544682", "Carlos Kvasir Lima", "Engenharia de Software", StatusMatricula.SUCESSO);
		ResultadoMatriculaDTO volta = desserializar(serializar(original));
		assertEquals(original.getRa(), volta.getRa());
		assertEquals(original.getNome(), volta.getNome());
		assertEquals(original.getCurso(), volta.getCurso());
		assertEquals(original.getStatus(), volta.getStatus());
	}
}
