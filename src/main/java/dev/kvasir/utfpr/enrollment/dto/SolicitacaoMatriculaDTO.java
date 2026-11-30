package dev.kvasir.utfpr.enrollment.dto;

/**
 * Solicitação de matrícula enviada pelo cliente via {@code POST /matriculas}
 * e publicada na fila de solicitações.
 *
 * @author Carlos Kvasir Lima
 */
public class SolicitacaoMatriculaDTO {

    /** Registro Acadêmico do aluno. */
    private String ra;

    /** Nome completo do aluno. */
    private String nome;

    /** Curso no qual o aluno deseja se matricular. */
    private String curso;

    /** Construtor vazio, necessário para o Jackson desserializar o JSON. */
    public SolicitacaoMatriculaDTO() {
    }

    /**
     * Construtor completo.
     *
     * @param ra    Registro Acadêmico
     * @param nome  nome do aluno
     * @param curso curso desejado
     */
    public SolicitacaoMatriculaDTO(String ra, String nome, String curso) {
        this.ra = ra;
        this.nome = nome;
        this.curso = curso;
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

    /** @return curso desejado */
    public String getCurso() {
        return curso;
    }

    /** @param curso curso desejado */
    public void setCurso(String curso) {
        this.curso = curso;
    }
}
