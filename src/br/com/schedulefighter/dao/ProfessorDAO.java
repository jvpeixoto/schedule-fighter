package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Professor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela professor) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class ProfessorDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Professor obj) throws SQLException {
        String sql = "INSERT INTO professor (id_usuario, biografia, graduacao) VALUES (?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_professor"})) {
            ps.setInt(1, obj.getIdUsuario());
            ps.setString(2, obj.getBiografia());
            ps.setString(3, obj.getGraduacao());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdProfessor(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Professor> listar() throws SQLException {
        String sql = "SELECT id_professor, id_usuario, biografia, graduacao FROM professor ORDER BY id_professor";
        List<Professor> lista = new ArrayList<>();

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
    public Professor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_professor, id_usuario, biografia, graduacao FROM professor WHERE id_professor = ?";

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

    /** Consulta o professor ligado a um usuário. Devolve null se não existir. */
    public Professor buscarPorIdUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT id_professor, id_usuario, biografia, graduacao FROM professor WHERE id_usuario = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarObjeto(rs);
                }
            }
        }
        return null;
    }

    /** Altera biografia e graduação do professor. */
    public void atualizar(Professor obj) throws SQLException {
        String sql = "UPDATE professor SET biografia = ?, graduacao = ? WHERE id_professor = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, obj.getBiografia());
            ps.setString(2, obj.getGraduacao());
            ps.setInt(3, obj.getIdProfessor());
            ps.executeUpdate();
        }
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Professor montarObjeto(ResultSet rs) throws SQLException {
        Professor obj = new Professor();
        obj.setIdProfessor(rs.getInt("id_professor"));
        obj.setIdUsuario(rs.getInt("id_usuario"));
        obj.setBiografia(rs.getString("biografia"));
        obj.setGraduacao(rs.getString("graduacao"));
        return obj;
    }
}
