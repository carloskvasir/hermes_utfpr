package dev.kvasir.utfpr.enrollment.controller;

import dev.kvasir.utfpr.enrollment.dto.SolicitacaoMatriculaDTO;
import dev.kvasir.utfpr.enrollment.producer.MatriculaProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST que recebe solicitações de matrícula.
 *
 * @author Carlos Kvasir Lima
 */
@RestController
public class MatriculaController {

    /** Serviço que publica a solicitação no RabbitMQ. */
    private final MatriculaProducer matriculaProducer;

    /** @param matriculaProducer produtor de mensagens, injetado pelo Spring */
    public MatriculaController(MatriculaProducer matriculaProducer) {
        this.matriculaProducer = matriculaProducer;
    }

    /**
     * {@code POST /matriculas}: recebe o JSON da solicitação e a envia para
     * processamento assíncrono. A validação dos campos é feita depois, pelo
     * consumidor, por isso a resposta é sempre 202 (aceito para processamento).
     *
     * @param solicitacao corpo JSON com ra, nome e curso
     * @return HTTP 202 com mensagem de confirmação
     */
    @PostMapping("/matriculas")
    public ResponseEntity<String> solicitar(@RequestBody SolicitacaoMatriculaDTO solicitacao) {
        matriculaProducer.enviarSolicitacao(solicitacao);
        return ResponseEntity.accepted().body("Solicitação de matrícula enviada para processamento.");
    }
}
