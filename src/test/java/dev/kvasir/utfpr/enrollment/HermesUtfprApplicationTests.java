package dev.kvasir.utfpr.enrollment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica que o contexto Spring sobe. Usa um endereço RabbitMQ fictício e
 * desliga o início dos listeners, para o teste não depender do CloudAMQP.
 */
@SpringBootTest(properties = {
		"spring.rabbitmq.addresses=amqp://guest:guest@localhost:5672",
		"spring.rabbitmq.listener.simple.auto-startup=false"
})
class HermesUtfprApplicationTests {

	@Test
	void contextLoads() {
	}

}
