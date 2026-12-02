package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Agendamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.LocalDate;
import br.com.schedulefighter.modelo.Pagamento;
import br.com.schedulefighter.excecao.RegraNegocioException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela agendamento) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class AgendamentoDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Agendamento obj) throws SQLException {
        String sql = "INSERT INTO agendamento (id_aluno, id_disponibilidade, status, data_reserva) VALUES (?, ?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_agendamento"})) {
            ps.setInt(1, obj.getIdAluno());
            ps.setInt(2, obj.getIdDisponibilidade());
            ps.setString(3, obj.getStatus());
            ps.setObject(4, obj.getDataReserva());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdAgendamento(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Agendamento> listar() throws SQLException {
        String sql = "SELECT id_agendamento, id_aluno, id_disponibilidade, status, data_reserva FROM agendamento ORDER BY id_agendamento";
        List<Agendamento> lista = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarObjeto(rs));
            }
        }
        return lista;
    }

    /** Consulta um registro pelo id. Devolve null se não encontrar. */
    public Agendamento buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_agendamento, id_aluno, id_disponibilidade, status, data_reserva FROM agendamento WHERE id_agendamento = ?";

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarObjeto(rs);
                }
            }
        }
        return null;
    }

    /**
     * Cria o agendamento e o pagamento pendente dele, na mesma transação.
     * Antes de gravar, confere as regras:
     *  - RN01: o horário não pode ter mais alunos ativos que o máximo da aula;
     *  - RN02: o aluno não pode agendar o mesmo horário duas vezes.
     */
    public void agendarComPagamento(Agendamento agendamento, Pagamento pagamento, int maxAlunos)
            throws SQLException, RegraNegocioException {

        String sqlTrava = "SELECT id_disponibilidade FROM disponibilidade "
                + "WHERE id_disponibilidade = ? FOR UPDATE";
        String sqlLotacao = "SELECT COUNT(*) FROM agendamento "
                + "WHERE id_disponibilidade = ? AND status <> 'CANCELADO'";
        String sqlRepetido = "SELECT COUNT(*) FROM agendamento "
                + "WHERE id_aluno = ? AND id_disponibilidade = ?";
        String sqlAgendamento = "INSERT INTO agendamento (id_aluno, id_disponibilidade, status, data_reserva) "
                + "VALUES (?, ?, ?, ?)";
        String sqlPagamento = "INSERT INTO pagamento (id_agendamento, valor, data_vencimento, status) "
                + "VALUES (?, ?, ?, 'PENDENTE')";

        try (Connection conexao = ConexaoFactory.getConexao()) {
            conexao.setAutoCommit(false);
            try {
                // Trava o horário: dois alunos não conseguem pegar a última vaga ao mesmo tempo
                try (PreparedStatement ps = conexao.prepareStatement(sqlTrava)) {
                    ps.setInt(1, agendamento.getIdDisponibilidade());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RegraNegocioException("Este horário não existe mais.");
                        }
                    }
                }

                int ocupados = contar(conexao, sqlLotacao, agendamento.getIdDisponibilidade());
                if (ocupados >= maxAlunos) {
                    throw new RegraNegocioException("Horário lotado: todas as " + maxAlunos
                            + " vagas já foram ocupadas.");
                }

                int repetidos = contar(conexao, sqlRepetido,
                        agendamento.getIdAluno(), agendamento.getIdDisponibilidade());
                if (repetidos > 0) {
                    throw new RegraNegocioException("Você já tem um agendamento neste horário.");
                }

                try (PreparedStatement ps = conexao.prepareStatement(sqlAgendamento, new String[] {"id_agendamento"})) {
                    ps.setInt(1, agendamento.getIdAluno());
                    ps.setInt(2, agendamento.getIdDisponibilidade());
                    ps.setString(3, agendamento.getStatus());
                    ps.setObject(4, agendamento.getDataReserva());
                    ps.executeUpdate();
                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        if (chaves.next()) {
                            agendamento.setIdAgendamento(chaves.getInt(1));
                        }
                    }
                }

                pagamento.setIdAgendamento(agendamento.getIdAgendamento());
                try (PreparedStatement ps = conexao.prepareStatement(sqlPagamento)) {
                    ps.setInt(1, pagamento.getIdAgendamento());
                    ps.setDouble(2, pagamento.getValor());
                    ps.setObject(3, pagamento.getDataVencimento());
                    ps.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException | RegraNegocioException e) {
                conexao.rollback();
                throw e;
            }
        }
    }

    /** Cancela o agendamento e, se ainda estiver pendente, o pagamento dele. */
    public void cancelar(int idAgendamento) throws SQLException {
        String sqlAgendamento = "UPDATE agendamento SET status = 'CANCELADO' WHERE id_agendamento = ?";
        String sqlPagamento = "UPDATE pagamento SET status = 'CANCELADO' "
                + "WHERE id_agendamento = ? AND status = 'PENDENTE'";

        try (Connection conexao = ConexaoFactory.getConexao()) {
            conexao.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conexao.prepareStatement(sqlAgendamento)) {
                    ps.setInt(1, idAgendamento);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conexao.prepareStatement(sqlPagamento)) {
                    ps.setInt(1, idAgendamento);
                    ps.executeUpdate();
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        }
    }

    /**
     * Histórico de agendamentos de um aluno.
     * Cada linha: id, aula, modalidade, professor, data, início, fim,
     * status do agendamento, valor, status do pagamento.
     */
    public List<Object[]> listarPorAluno(int idAluno) throws SQLException {
        String sql = "SELECT ag.id_agendamento, a.titulo, m.nome, u.nome, d.data, d.hora_inicio, d.hora_fim, "
                + "ag.status, pg.valor, pg.status "
                + "FROM agendamento ag "
                + "JOIN disponibilidade d ON d.id_disponibilidade = ag.id_disponibilidade "
                + "JOIN aula a ON a.id_aula = d.id_aula "
                + "JOIN modalidade m ON m.id_modalidade = a.id_modalidade "
                + "JOIN professor p ON p.id_professor = a.id_professor "
                + "JOIN usuario u ON u.id_usuario = p.id_usuario "
                + "JOIN pagamento pg ON pg.id_agendamento = ag.id_agendamento "
                + "WHERE ag.id_aluno = ? ORDER BY d.data DESC, d.hora_inicio DESC";
        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    linhas.add(new Object[] {
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getObject(5, LocalDate.class),
                        rs.getObject(6, LocalTime.class),
                        rs.getObject(7, LocalTime.class),
                        rs.getString(8),
                        rs.getDouble(9),
                        rs.getString(10)
                    });
                }
            }
        }
        return linhas;
    }

    /**
     * Alunos agendados em um horário (visão do professor).
     * Cada linha: nome, e-mail, telefone, status do agendamento, status do pagamento.
     */
    public List<Object[]> listarAlunosDoHorario(int idDisponibilidade) throws SQLException {
        String sql = "SELECT u.nome, u.email, u.telefone, ag.status, pg.status "
                + "FROM agendamento ag "
                + "JOIN aluno al ON al.id_aluno = ag.id_aluno "
                + "JOIN usuario u ON u.id_usuario = al.id_usuario "
                + "JOIN pagamento pg ON pg.id_agendamento = ag.id_agendamento "
                + "WHERE ag.id_disponibilidade = ? ORDER BY u.nome";
        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idDisponibilidade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    linhas.add(new Object[] {
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5)
                    });
                }
            }
        }
        return linhas;
    }

    /** Conta registros. Os "?" do SQL recebem, em ordem, os números passados em parametros. */
    private int contar(Connection conexao, String sql, int... parametros) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setInt(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Agendamento montarObjeto(ResultSet rs) throws SQLException {
        Agendamento obj = new Agendamento();
        obj.setIdAgendamento(rs.getInt("id_agendamento"));
        obj.setIdAluno(rs.getInt("id_aluno"));
        obj.setIdDisponibilidade(rs.getInt("id_disponibilidade"));
        obj.setStatus(rs.getString("status"));
        obj.setDataReserva(rs.getObject("data_reserva", LocalDateTime.class));
        return obj;
    }
}
