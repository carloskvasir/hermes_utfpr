package dev.kvasir.utfpr.enrollment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação: API REST de matrículas com processamento
 * assíncrono via RabbitMQ (CloudAMQP).
 *
 * @author Carlos Kvasir Lima
 */
@SpringBootApplication
public class HermesUtfprApplication {

	public static void main(String[] args) {
		SpringApplication.run(HermesUtfprApplication.class, args);
	}

}
