package br.com.schedulefighter.modelo;

/**
 * Tabela associativa entre professor e modalidade.
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class ProfessorModalidade {

    private int idProfessor;
    private int idModalidade;

    public ProfessorModalidade() {
    }

    public ProfessorModalidade(int idProfessor, int idModalidade) {
        this.idProfessor = idProfessor;
        this.idModalidade = idModalidade;
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(int idProfessor) {
        this.idProfessor = idProfessor;
    }

    public int getIdModalidade() {
        return idModalidade;
    }

    public void setIdModalidade(int idModalidade) {
        this.idModalidade = idModalidade;
    }

    @Override
    public String toString() {
        return "ProfessorModalidade{"
                + "idProfessor=" + idProfessor
                + ", idModalidade=" + idModalidade
                + "}";
    }
}
