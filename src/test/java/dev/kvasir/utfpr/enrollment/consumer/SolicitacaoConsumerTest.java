package dev.kvasir.utfpr.enrollment.consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import dev.kvasir.utfpr.enrollment.dto.ResultadoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.dto.SolicitacaoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.dto.StatusMatricula;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/** Testa a regra de validação do {@link SolicitacaoConsumer} sem precisar do RabbitMQ. */
class SolicitacaoConsumerTest {

	private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
	private final SolicitacaoConsumer consumer = new SolicitacaoConsumer(rabbitTemplate, "ex", "rk");

	/** Processa a solicitação e devolve o resultado publicado. */
	private ResultadoMatriculaDTO processar(SolicitacaoMatriculaDTO solicitacao) {
		consumer.processar(solicitacao);
		ArgumentCaptor<ResultadoMatriculaDTO> captor = ArgumentCaptor.forClass(ResultadoMatriculaDTO.class);
		verify(rabbitTemplate).convertAndSend(eq("ex"), eq("rk"), captor.capture());
		return captor.getValue();
	}

	@Test
	void camposPreenchidosGeramSucesso() {
		ResultadoMatriculaDTO r = processar(new SolicitacaoMatriculaDTO("25544682", "Carlos Kvasir Lima", "Engenharia de Software"));
		assertEquals(StatusMatricula.SUCESSO, r.getStatus());
		assertEquals("Carlos Kvasir Lima", r.getNome());
	}

	@Test
	void campoEmBrancoGeraFalha() {
		assertEquals(StatusMatricula.FALHA, processar(new SolicitacaoMatriculaDTO("25544682", "Carlos Kvasir Lima", "  ")).getStatus());
	}

	@Test
	void campoNuloGeraFalha() {
		assertEquals(StatusMatricula.FALHA, processar(new SolicitacaoMatriculaDTO(null, "Carlos Kvasir Lima", "Engenharia")).getStatus());
	}
}
