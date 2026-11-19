package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela usuario) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class UsuarioDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Usuario obj) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, senha, telefone, tipo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_usuario"})) {
            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getEmail());
            ps.setString(3, obj.getSenha());
            ps.setString(4, obj.getTelefone());
            ps.setString(5, obj.getTipo());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdUsuario(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT id_usuario, nome, email, senha, telefone, tipo FROM usuario ORDER BY id_usuario";
        List<Usuario> lista = new ArrayList<>();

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
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_usuario, nome, email, senha, telefone, tipo FROM usuario WHERE id_usuario = ?";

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
    private Usuario montarObjeto(ResultSet rs) throws SQLException {
        Usuario obj = new Usuario();
        obj.setIdUsuario(rs.getInt("id_usuario"));
        obj.setNome(rs.getString("nome"));
        obj.setEmail(rs.getString("email"));
        obj.setSenha(rs.getString("senha"));
        obj.setTelefone(rs.getString("telefone"));
        obj.setTipo(rs.getString("tipo"));
        return obj;
    }
}
