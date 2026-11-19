package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Agendamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
