package br.com.schedulefighter.modelo;

/**
 * Aula oferecida por um professor em uma modalidade (tabela aula).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Aula {

    private int idAula;
    private int idProfessor;
    private int idModalidade;
    private String titulo;
    private String descricao;
    private int duracaoMinutos;
    private double valor;
    private int maxAlunos;
    private boolean ativa;

    public Aula() {
    }

    public Aula(int idAula, int idProfessor, int idModalidade, String titulo, String descricao, int duracaoMinutos, double valor, int maxAlunos, boolean ativa) {
        this.idAula = idAula;
        this.idProfessor = idProfessor;
        this.idModalidade = idModalidade;
        this.titulo = titulo;
        this.descricao = descricao;
        this.duracaoMinutos = duracaoMinutos;
        this.valor = valor;
        this.maxAlunos = maxAlunos;
        this.ativa = ativa;
    }

    public int getIdAula() {
        return idAula;
    }

    public void setIdAula(int idAula) {
        this.idAula = idAula;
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public int getMaxAlunos() {
        return maxAlunos;
    }

    public void setMaxAlunos(int maxAlunos) {
        this.maxAlunos = maxAlunos;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public String toString() {
        return "Aula{"
                + "idAula=" + idAula
                + ", idProfessor=" + idProfessor
                + ", idModalidade=" + idModalidade
                + ", titulo=" + titulo
                + ", descricao=" + descricao
                + ", duracaoMinutos=" + duracaoMinutos
                + ", valor=" + valor
                + ", maxAlunos=" + maxAlunos
                + ", ativa=" + ativa
                + "}";
    }
}
