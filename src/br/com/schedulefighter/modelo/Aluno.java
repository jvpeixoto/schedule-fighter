package br.com.schedulefighter.modelo;

import java.time.LocalDate;

/**
 * Dados específicos do aluno (tabela aluno).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Aluno {

    private int idAluno;
    private int idUsuario;
    private LocalDate dataNascimento;
    private String graduacao;

    public Aluno() {
    }

    public Aluno(int idAluno, int idUsuario, LocalDate dataNascimento, String graduacao) {
        this.idAluno = idAluno;
        this.idUsuario = idUsuario;
        this.dataNascimento = dataNascimento;
        this.graduacao = graduacao;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(int idAluno) {
        this.idAluno = idAluno;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getGraduacao() {
        return graduacao;
    }

    public void setGraduacao(String graduacao) {
        this.graduacao = graduacao;
    }

    @Override
    public String toString() {
        return "Aluno{"
                + "idAluno=" + idAluno
                + ", idUsuario=" + idUsuario
                + ", dataNascimento=" + dataNascimento
                + ", graduacao=" + graduacao
                + "}";
    }
}
