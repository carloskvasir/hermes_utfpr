package dev.kvasir.utfpr.enrollment.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do RabbitMQ.
 *
 * <p>Exchange, filas e bindings NÃO são declarados aqui: já foram criados pelo
 * professor no CloudAMQP compartilhado. Recriá-los poderia causar erro de
 * permissão ou PRECONDITION_FAILED.</p>
 *
 * @author Carlos Kvasir Lima
 */
@Configuration
public class RabbitConfig {

    /**
     * Conversor de mensagens para JSON.
     *
     * <p>O Spring Boot detecta este bean e o aplica automaticamente ao
     * {@code RabbitTemplate} (envio) e aos {@code @RabbitListener} (recebimento),
     * de modo que os DTOs trafeguem como JSON, como exige o enunciado.</p>
     *
     * <p>Usa-se {@link JacksonJsonMessageConverter} (Jackson 3), pois o Spring Boot 4
     * não traz o Jackson 2 exigido pelo antigo {@code Jackson2JsonMessageConverter}.</p>
     *
     * @return conversor JSON usado em todas as mensagens
     */
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
