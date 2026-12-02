package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Aluno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela aluno) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class AlunoDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Aluno obj) throws SQLException {
        String sql = "INSERT INTO aluno (id_usuario, data_nascimento, graduacao) VALUES (?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_aluno"})) {
            ps.setInt(1, obj.getIdUsuario());
            if (obj.getDataNascimento() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setObject(2, obj.getDataNascimento());
            }
            ps.setString(3, obj.getGraduacao());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdAluno(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Aluno> listar() throws SQLException {
        String sql = "SELECT id_aluno, id_usuario, data_nascimento, graduacao FROM aluno ORDER BY id_aluno";
        List<Aluno> lista = new ArrayList<>();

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
    public Aluno buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_aluno, id_usuario, data_nascimento, graduacao FROM aluno WHERE id_aluno = ?";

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

    /** Consulta o aluno ligado a um usuário. Devolve null se não existir. */
    public Aluno buscarPorIdUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT id_aluno, id_usuario, data_nascimento, graduacao FROM aluno WHERE id_usuario = ?";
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

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Aluno montarObjeto(ResultSet rs) throws SQLException {
        Aluno obj = new Aluno();
        obj.setIdAluno(rs.getInt("id_aluno"));
        obj.setIdUsuario(rs.getInt("id_usuario"));
        obj.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        obj.setGraduacao(rs.getString("graduacao"));
        return obj;
    }
}
