package br.com.schedulefighter.servico;

import br.com.schedulefighter.dao.AgendamentoDAO;
import br.com.schedulefighter.dao.AulaDAO;
import br.com.schedulefighter.dao.DisponibilidadeDAO;
import br.com.schedulefighter.dao.PagamentoDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Agendamento;
import br.com.schedulefighter.modelo.Aluno;
import br.com.schedulefighter.modelo.Aula;
import br.com.schedulefighter.modelo.Disponibilidade;
import br.com.schedulefighter.modelo.Pagamento;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Regras de negócio de agendamentos e pagamentos (RF07 a RF10).
 */
public class AgendamentoServico {

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final DisponibilidadeDAO disponibilidadeDAO = new DisponibilidadeDAO();
    private final AulaDAO aulaDAO = new AulaDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    /**
     * Agenda o aluno em um horário e cria o pagamento pendente.
     * RN03: aula desativada não pode ser agendada.
     * RN06: só dá para agendar horários que ainda vão acontecer.
     * RN01 e RN02 são conferidas dentro do AgendamentoDAO, na mesma transação.
     */
    public Pagamento agendar(Aluno aluno, int idDisponibilidade)
            throws SQLException, RegraNegocioException {

        Disponibilidade horario = disponibilidadeDAO.buscarPorId(idDisponibilidade);
        if (horario == null) {
            throw new RegraNegocioException("Este horário não existe mais.");
        }

        Aula aula = aulaDAO.buscarPorId(horario.getIdAula());
        if (aula == null || !aula.isAtiva()) {
            throw new RegraNegocioException("Esta aula está desativada e não aceita agendamentos.");
        }

        LocalDateTime inicio = LocalDateTime.of(horario.getData(), horario.getHoraInicio());
        if (!inicio.isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException("Este horário já passou. Escolha uma data futura.");
        }

        Agendamento agendamento = new Agendamento(0, aluno.getIdAluno(), idDisponibilidade,
                "PENDENTE", LocalDateTime.now());
        Pagamento pagamento = new Pagamento(0, 0, aula.getValor(), horario.getData(),
                null, null, "PENDENTE");

        agendamentoDAO.agendarComPagamento(agendamento, pagamento, aula.getMaxAlunos());
        return pagamento;
    }

    /** RF09: o aluno cancela um agendamento. */
    public void cancelar(int idAgendamento, String statusAtual)
            throws SQLException, RegraNegocioException {
        if ("CANCELADO".equals(statusAtual)) {
            throw new RegraNegocioException("Este agendamento já está cancelado.");
        }
        agendamentoDAO.cancelar(idAgendamento);
    }

    /** Confere se o pagamento ainda pode ser feito. Lança erro se já foi pago ou cancelado. */
    public void conferirPodePagar(String statusPagamento) throws RegraNegocioException {
        if ("PAGO".equals(statusPagamento)) {
            throw new RegraNegocioException("Este agendamento já foi pago.");
        }
        if ("CANCELADO".equals(statusPagamento)) {
            throw new RegraNegocioException("Este agendamento foi cancelado e não pode ser pago.");
        }
    }

    /** RF10: registra o pagamento de um agendamento. */
    public void registrarPagamento(int idAgendamento, String statusPagamento, String forma)
            throws SQLException, RegraNegocioException {
        conferirPodePagar(statusPagamento);
        pagamentoDAO.registrarPagamento(idAgendamento, forma);
    }
}
