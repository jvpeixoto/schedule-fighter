package br.com.schedulefighter.modelo;

import java.time.LocalDateTime;

/**
 * Reserva de um aluno em uma disponibilidade (tabela agendamento).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Agendamento {

    private int idAgendamento;
    private int idAluno;
    private int idDisponibilidade;
    private String status;
    private LocalDateTime dataReserva;

    public Agendamento() {
    }

    public Agendamento(int idAgendamento, int idAluno, int idDisponibilidade, String status, LocalDateTime dataReserva) {
        this.idAgendamento = idAgendamento;
        this.idAluno = idAluno;
        this.idDisponibilidade = idDisponibilidade;
        this.status = status;
        this.dataReserva = dataReserva;
    }

    public int getIdAgendamento() {
        return idAgendamento;
    }

    public void setIdAgendamento(int idAgendamento) {
        this.idAgendamento = idAgendamento;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(int idAluno) {
        this.idAluno = idAluno;
    }

    public int getIdDisponibilidade() {
        return idDisponibilidade;
    }

    public void setIdDisponibilidade(int idDisponibilidade) {
        this.idDisponibilidade = idDisponibilidade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataReserva() {
        return dataReserva;
    }

    public void setDataReserva(LocalDateTime dataReserva) {
        this.dataReserva = dataReserva;
    }

    @Override
    public String toString() {
        return "Agendamento{"
                + "idAgendamento=" + idAgendamento
                + ", idAluno=" + idAluno
                + ", idDisponibilidade=" + idDisponibilidade
                + ", status=" + status
                + ", dataReserva=" + dataReserva
                + "}";
    }
}
