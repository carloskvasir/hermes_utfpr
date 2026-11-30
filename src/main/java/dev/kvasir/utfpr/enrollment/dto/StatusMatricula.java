package dev.kvasir.utfpr.enrollment.dto;

/**
 * Status do processamento de uma solicitação de matrícula.
 *
 * <p>No JSON o valor trafega como o próprio nome da constante
 * ({@code "SUCESSO"} ou {@code "FALHA"}), que é o contrato exigido pelo enunciado.</p>
 *
 * @author Carlos Kvasir Lima
 */
public enum StatusMatricula {

    /** Todos os campos da solicitação estão preenchidos. */
    SUCESSO,

    /** Algum campo da solicitação está ausente ou em branco. */
    FALHA
}
