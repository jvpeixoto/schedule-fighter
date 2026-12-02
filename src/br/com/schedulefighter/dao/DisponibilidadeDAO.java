package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Disponibilidade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela disponibilidade) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class DisponibilidadeDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Disponibilidade obj) throws SQLException {
        String sql = "INSERT INTO disponibilidade (id_aula, data, hora_inicio, hora_fim) VALUES (?, ?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_disponibilidade"})) {
            ps.setInt(1, obj.getIdAula());
            ps.setObject(2, obj.getData());
            ps.setObject(3, obj.getHoraInicio());
            ps.setObject(4, obj.getHoraFim());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdDisponibilidade(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Disponibilidade> listar() throws SQLException {
        String sql = "SELECT id_disponibilidade, id_aula, data, hora_inicio, hora_fim FROM disponibilidade ORDER BY id_disponibilidade";
        List<Disponibilidade> lista = new ArrayList<>();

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
    public Disponibilidade buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_disponibilidade, id_aula, data, hora_inicio, hora_fim FROM disponibilidade WHERE id_disponibilidade = ?";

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

    /** Altera data e horários de uma disponibilidade. */
    public void atualizar(Disponibilidade obj) throws SQLException {
        String sql = "UPDATE disponibilidade SET data = ?, hora_inicio = ?, hora_fim = ? "
                + "WHERE id_disponibilidade = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setObject(1, obj.getData());
            ps.setObject(2, obj.getHoraInicio());
            ps.setObject(3, obj.getHoraFim());
            ps.setInt(4, obj.getIdDisponibilidade());
            ps.executeUpdate();
        }
    }

    /** Exclui uma disponibilidade. O banco recusa se já houver agendamentos nela. */
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM disponibilidade WHERE id_disponibilidade = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Lista os horários de uma aula. */
    public List<Disponibilidade> listarPorAula(int idAula) throws SQLException {
        String sql = "SELECT id_disponibilidade, id_aula, data, hora_inicio, hora_fim "
                + "FROM disponibilidade WHERE id_aula = ? ORDER BY data, hora_inicio";
        List<Disponibilidade> lista = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idAula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarObjeto(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todos os horários das aulas de um professor (com o título da aula).
     * Cada linha: id, título, data, hora início, hora fim.
     */
    public List<Object[]> listarPorProfessor(int idProfessor) throws SQLException {
        String sql = "SELECT d.id_disponibilidade, a.titulo, d.data, d.hora_inicio, d.hora_fim "
                + "FROM disponibilidade d JOIN aula a ON a.id_aula = d.id_aula "
                + "WHERE a.id_professor = ? ORDER BY d.data, d.hora_inicio";
        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    linhas.add(new Object[] {
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getObject(3, LocalDate.class),
                        rs.getObject(4, LocalTime.class),
                        rs.getObject(5, LocalTime.class)
                    });
                }
            }
        }
        return linhas;
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Disponibilidade montarObjeto(ResultSet rs) throws SQLException {
        Disponibilidade obj = new Disponibilidade();
        obj.setIdDisponibilidade(rs.getInt("id_disponibilidade"));
        obj.setIdAula(rs.getInt("id_aula"));
        obj.setData(rs.getObject("data", LocalDate.class));
        obj.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        obj.setHoraFim(rs.getObject("hora_fim", LocalTime.class));
        return obj;
    }
}
