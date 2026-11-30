package dev.kvasir.utfpr.enrollment.consumer;

import dev.kvasir.utfpr.enrollment.dto.ResultadoMatriculaDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor da fila de resultados: exibe no console o desfecho de cada matrícula.
 *
 * @author Carlos Kvasir Lima
 */
@Component
public class ResultadoConsumer {

    /**
     * Chamado a cada mensagem da fila de resultados.
     *
     * @param resultado resultado desserializado do JSON
     */
    @RabbitListener(queues = "${app.rabbitmq.queues.resultado}")
    public void exibir(ResultadoMatriculaDTO resultado) {
        // %s sobre o enum imprime o nome da constante (SUCESSO ou FALHA), pois toString() não é sobrescrito
        System.out.printf("Matrícula do aluno %s (RA: %s) processada com status %s.%n",
                resultado.getNome(), resultado.getRa(), resultado.getStatus());
    }
}
