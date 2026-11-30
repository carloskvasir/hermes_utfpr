package dev.kvasir.utfpr.enrollment.producer;

import dev.kvasir.utfpr.enrollment.dto.SolicitacaoMatriculaDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Serviço que publica solicitações de matrícula no RabbitMQ.
 *
 * @author Carlos Kvasir Lima
 */
@Service
public class MatriculaProducer {

    /** Template do Spring AMQP usado para enviar mensagens (já com conversor JSON). */
    private final RabbitTemplate rabbitTemplate;

    /** Nome da exchange (propriedade {@code app.rabbitmq.exchange}). */
    private final String exchange;

    /** Routing key das solicitações (propriedade {@code app.rabbitmq.routing-keys.solicitadas}). */
    private final String routingKeySolicitadas;

    /**
     * @param rabbitTemplate        template de envio, injetado pelo Spring
     * @param exchange              exchange de destino
     * @param routingKeySolicitadas routing key que leva à fila de solicitações
     */
    public MatriculaProducer(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.exchange}") String exchange,
            @Value("${app.rabbitmq.routing-keys.solicitadas}") String routingKeySolicitadas) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeySolicitadas = routingKeySolicitadas;
    }

    /**
     * Publica a solicitação na exchange; o conversor a serializa como JSON.
     *
     * @param dto solicitação de matrícula recebida pela API REST
     */
    public void enviarSolicitacao(SolicitacaoMatriculaDTO dto) {
        rabbitTemplate.convertAndSend(exchange, routingKeySolicitadas, dto);
    }
}
