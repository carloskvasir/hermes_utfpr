package dev.kvasir.utfpr.enrollment.consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.kvasir.utfpr.enrollment.dto.ResultadoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.dto.StatusMatricula;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Verifica a frase exata impressa no console pelo {@link ResultadoConsumer},
 * conforme o enunciado, capturando {@code System.out}.
 *
 * @author Carlos Kvasir Lima
 */
class ResultadoConsumerTest {

	private final ResultadoConsumer consumer = new ResultadoConsumer();

	/** Executa o consumidor capturando o que ele escreve em {@code System.out}. */
	private String capturarSaida(ResultadoMatriculaDTO resultado) {
		PrintStream original = System.out;
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		try {
			System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
			consumer.exibir(resultado);
		} finally {
			// Restaura o stream original mesmo se o consumidor lançar exceção
			System.setOut(original);
		}
		return buffer.toString(StandardCharsets.UTF_8);
	}

	@Test
	void imprimeFraseExataParaSucesso() {
		String saida = capturarSaida(new ResultadoMatriculaDTO(
				"25544682", "Carlos Kvasir Lima", "Engenharia de Software", StatusMatricula.SUCESSO));
		assertEquals("Matrícula do aluno Carlos Kvasir Lima (RA: 25544682) processada com status SUCESSO."
				+ System.lineSeparator(), saida);
	}

	@Test
	void imprimeFraseExataParaFalha() {
		String saida = capturarSaida(new ResultadoMatriculaDTO(
				"25544682", "Carlos Kvasir Lima", "", StatusMatricula.FALHA));
		assertEquals("Matrícula do aluno Carlos Kvasir Lima (RA: 25544682) processada com status FALHA."
				+ System.lineSeparator(), saida);
	}
}
