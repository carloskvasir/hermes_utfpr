package dev.kvasir.utfpr.enrollment.consumer;

import dev.kvasir.utfpr.enrollment.dto.ResultadoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.dto.SolicitacaoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.dto.StatusMatricula;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Consumidor da fila de solicitações: valida cada solicitação e publica o
 * resultado (SUCESSO ou FALHA) na fila de resultados.
 *
 * @author Carlos Kvasir Lima
 */
@Component
public class SolicitacaoConsumer {

    /** Template usado para publicar o resultado. */
    private final RabbitTemplate rabbitTemplate;

    /** Nome da exchange (propriedade {@code app.rabbitmq.exchange}). */
    private final String exchange;

    /** Routing key dos resultados (propriedade {@code app.rabbitmq.routing-keys.resultado}). */
    private final String routingKeyResultado;

    /**
     * @param rabbitTemplate      template de envio, injetado pelo Spring
     * @param exchange            exchange de destino
     * @param routingKeyResultado routing key que leva à fila de resultados
     */
    public SolicitacaoConsumer(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.exchange}") String exchange,
            @Value("${app.rabbitmq.routing-keys.resultado}") String routingKeyResultado) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyResultado = routingKeyResultado;
    }

    /**
     * Chamado a cada mensagem da fila de solicitações. A solicitação é válida
     * somente se ra, nome e curso estiverem preenchidos (não nulos nem em branco).
     *
     * @param solicitacao solicitação desserializada do JSON
     */
    @RabbitListener(queues = "${app.rabbitmq.queues.solicitadas}")
    public void processar(SolicitacaoMatriculaDTO solicitacao) {
        boolean camposValidos = preenchido(solicitacao.getRa())
                && preenchido(solicitacao.getNome())
                && preenchido(solicitacao.getCurso());

        StatusMatricula status = camposValidos ? StatusMatricula.SUCESSO : StatusMatricula.FALHA;

        // Copia os dados da solicitação e acrescenta o status do processamento
        ResultadoMatriculaDTO resultado = new ResultadoMatriculaDTO(
                solicitacao.getRa(), solicitacao.getNome(), solicitacao.getCurso(), status);

        rabbitTemplate.convertAndSend(exchange, routingKeyResultado, resultado);
    }

    /**
     * @param valor texto a verificar
     * @return {@code true} se o texto não é nulo nem composto só de espaços
     */
    private boolean preenchido(String valor) {
        return valor != null && !valor.isBlank();
    }
}
