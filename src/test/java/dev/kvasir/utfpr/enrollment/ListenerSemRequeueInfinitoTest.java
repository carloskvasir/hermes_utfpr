package dev.kvasir.utfpr.enrollment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.beans.DirectFieldAccessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Garante que a propriedade
 * {@code spring.rabbitmq.listener.simple.default-requeue-rejected=false} do
 * {@code application.yml} chega de fato ao container factory dos listeners.
 *
 * <p>Sem isso, uma mensagem venenosa (ex.: JSON malformado) que faça o listener
 * lançar exceção seria recolocada na fila e reentregue indefinidamente no
 * broker compartilhado. Usa um endereço RabbitMQ fictício e desliga o início
 * dos listeners, então não depende do CloudAMQP.
 *
 * @author Carlos Kvasir Lima
 */
@SpringBootTest(properties = {
		"spring.rabbitmq.addresses=amqp://guest:guest@localhost:5672",
		"spring.rabbitmq.listener.simple.auto-startup=false"
})
class ListenerSemRequeueInfinitoTest {

	@Autowired
	private SimpleRabbitListenerContainerFactory containerFactory;

	/**
	 * O container factory não expõe getter para a flag, então ela é lida por
	 * reflexão (DirectFieldAccessor) do campo {@code defaultRequeueRejected}.
	 */
	@Test
	void naoRecolocaNaFilaMensagemRejeitada() {
		Object valor = new DirectFieldAccessor(containerFactory)
				.getPropertyValue("defaultRequeueRejected");

		assertThat(valor).isEqualTo(Boolean.FALSE);
	}

}
