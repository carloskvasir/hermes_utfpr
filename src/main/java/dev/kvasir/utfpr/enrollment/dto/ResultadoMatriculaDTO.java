package dev.kvasir.utfpr.enrollment.dto;

/**
 * Resultado do processamento de uma solicitação de matrícula, publicado
 * na fila de resultados.
 *
 * @author Carlos Kvasir Lima
 */
public class ResultadoMatriculaDTO {

    /** Status quando todos os campos da solicitação estão preenchidos. */
    public static final String SUCESSO = "SUCESSO";

    /** Status quando algum campo da solicitação está ausente ou em branco. */
    public static final String FALHA = "FALHA";

    /** Registro Acadêmico do aluno. */
    private String ra;

    /** Nome completo do aluno. */
    private String nome;

    /** Curso solicitado. */
    private String curso;

    /** Resultado do processamento: {@code "SUCESSO"} ou {@code "FALHA"}. */
    private String status;

    /** Construtor vazio, necessário para o Jackson desserializar o JSON. */
    public ResultadoMatriculaDTO() {
    }

    /**
     * Construtor completo.
     *
     * @param ra     Registro Acadêmico
     * @param nome   nome do aluno
     * @param curso  curso solicitado
     * @param status {@code "SUCESSO"} ou {@code "FALHA"}
     */
    public ResultadoMatriculaDTO(String ra, String nome, String curso, String status) {
        this.ra = ra;
        this.nome = nome;
        this.curso = curso;
        this.status = status;
    }

    /** @return Registro Acadêmico do aluno */
    public String getRa() {
        return ra;
    }

    /** @param ra Registro Acadêmico do aluno */
    public void setRa(String ra) {
        this.ra = ra;
    }

    /** @return nome do aluno */
    public String getNome() {
        return nome;
    }

    /** @param nome nome do aluno */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /** @return curso solicitado */
    public String getCurso() {
        return curso;
    }

    /** @param curso curso solicitado */
    public void setCurso(String curso) {
        this.curso = curso;
    }

    /** @return status do processamento ({@code "SUCESSO"} ou {@code "FALHA"}) */
    public String getStatus() {
        return status;
    }

    /** @param status status do processamento */
    public void setStatus(String status) {
        this.status = status;
    }
}
