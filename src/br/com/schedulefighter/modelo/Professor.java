package br.com.schedulefighter.modelo;

/**
 * Dados específicos do professor (tabela professor).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Professor {

    private int idProfessor;
    private int idUsuario;
    private String biografia;
    private String graduacao;

    public Professor() {
    }

    public Professor(int idProfessor, int idUsuario, String biografia, String graduacao) {
        this.idProfessor = idProfessor;
        this.idUsuario = idUsuario;
        this.biografia = biografia;
        this.graduacao = graduacao;
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(int idProfessor) {
        this.idProfessor = idProfessor;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    public String getGraduacao() {
        return graduacao;
    }

    public void setGraduacao(String graduacao) {
        this.graduacao = graduacao;
    }

    @Override
    public String toString() {
        return "Professor{"
                + "idProfessor=" + idProfessor
                + ", idUsuario=" + idUsuario
                + ", biografia=" + biografia
                + ", graduacao=" + graduacao
                + "}";
    }
}
