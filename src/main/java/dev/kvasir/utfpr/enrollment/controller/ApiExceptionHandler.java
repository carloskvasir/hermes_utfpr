package dev.kvasir.utfpr.enrollment.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Tratamento global de erros da API REST.
 *
 * <p>Corpo de erro: {@link ProblemDetail} (RFC 9457, {@code application/problem+json}),
 * formato padrão do Spring, com {@code status}, {@code title} e {@code detail}
 * em português.
 *
 * @author Carlos Kvasir Lima
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Converte falhas de comunicação com o RabbitMQ (ex.: {@code AmqpConnectException}
     * com o broker fora do ar) em HTTP 503, em vez do 500 genérico.
     *
     * <p>A causa completa vai apenas para o log; a resposta ao cliente traz só uma
     * mensagem fixa, para não vazar host, URL ou credenciais do broker.
     *
     * @param ex exceção lançada pelo Spring AMQP ao publicar a mensagem
     * @return problema HTTP 503 com mensagem amigável
     */
    @ExceptionHandler(AmqpException.class)
    public ProblemDetail tratarBrokerIndisponivel(AmqpException ex) {
        log.error("Falha ao publicar solicitação no RabbitMQ", ex);

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "O serviço de matrículas está temporariamente indisponível. Tente novamente em instantes.");
        problema.setTitle("Serviço indisponível");
        return problema;
    }
}
