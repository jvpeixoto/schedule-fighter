package br.com.schedulefighter.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cada data e horário em que uma aula acontece (tabela disponibilidade).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Disponibilidade {

    private int idDisponibilidade;
    private int idAula;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;

    public Disponibilidade() {
    }

    public Disponibilidade(int idDisponibilidade, int idAula, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        this.idDisponibilidade = idDisponibilidade;
        this.idAula = idAula;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public int getIdDisponibilidade() {
        return idDisponibilidade;
    }

    public void setIdDisponibilidade(int idDisponibilidade) {
        this.idDisponibilidade = idDisponibilidade;
    }

    public int getIdAula() {
        return idAula;
    }

    public void setIdAula(int idAula) {
        this.idAula = idAula;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    @Override
    public String toString() {
        return "Disponibilidade{"
                + "idDisponibilidade=" + idDisponibilidade
                + ", idAula=" + idAula
                + ", data=" + data
                + ", horaInicio=" + horaInicio
                + ", horaFim=" + horaFim
                + "}";
    }
}
