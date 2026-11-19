package br.com.schedulefighter.modelo;

import java.time.LocalDate;

/**
 * Cobrança de cada agendamento (tabela pagamento).
 * Chaves estrangeiras são guardadas como o id da outra tabela.
 */
public class Pagamento {

    private int idPagamento;
    private int idAgendamento;
    private double valor;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private String formaPagamento;
    private String status;

    public Pagamento() {
    }

    public Pagamento(int idPagamento, int idAgendamento, double valor, LocalDate dataVencimento, LocalDate dataPagamento, String formaPagamento, String status) {
        this.idPagamento = idPagamento;
        this.idAgendamento = idAgendamento;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.dataPagamento = dataPagamento;
        this.formaPagamento = formaPagamento;
        this.status = status;
    }

    public int getIdPagamento() {
        return idPagamento;
    }

    public void setIdPagamento(int idPagamento) {
        this.idPagamento = idPagamento;
    }

    public int getIdAgendamento() {
        return idAgendamento;
    }

    public void setIdAgendamento(int idAgendamento) {
        this.idAgendamento = idAgendamento;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Pagamento{"
                + "idPagamento=" + idPagamento
                + ", idAgendamento=" + idAgendamento
                + ", valor=" + valor
                + ", dataVencimento=" + dataVencimento
                + ", dataPagamento=" + dataPagamento
                + ", formaPagamento=" + formaPagamento
                + ", status=" + status
                + "}";
    }
}
