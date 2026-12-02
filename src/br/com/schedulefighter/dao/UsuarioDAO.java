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

    /** Consulta um usuário pelo e-mail (usado no login). Devolve null se não existir. */
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT id_usuario, nome, email, senha, telefone, tipo FROM usuario WHERE email = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarObjeto(rs);
                }
            }
        }
        return null;
    }

    /** Altera nome, e-mail e telefone. A senha e o tipo não mudam aqui. */
    public void atualizar(Usuario obj) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, email = ?, telefone = ? WHERE id_usuario = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getEmail());
            ps.setString(3, obj.getTelefone());
            ps.setInt(4, obj.getIdUsuario());
            ps.executeUpdate();
        }
    }

    /**
     * Cadastra o usuário e cria também a linha de aluno ou de professor.
     * Tudo na mesma transação: ou grava os dois, ou não grava nenhum.
     */
    public void cadastrar(Usuario obj) throws SQLException {
        String sqlUsuario = "INSERT INTO usuario (nome, email, senha, telefone, tipo) VALUES (?, ?, ?, ?, ?)";
        String sqlAluno = "INSERT INTO aluno (id_usuario) VALUES (?)";
        String sqlProfessor = "INSERT INTO professor (id_usuario) VALUES (?)";

        try (Connection conexao = ConexaoFactory.getConexao()) {
            conexao.setAutoCommit(false);
            try {
                int idUsuario = 0;
                try (PreparedStatement ps = conexao.prepareStatement(sqlUsuario, new String[] {"id_usuario"})) {
                    ps.setString(1, obj.getNome());
                    ps.setString(2, obj.getEmail());
                    ps.setString(3, obj.getSenha());
                    ps.setString(4, obj.getTelefone());
                    ps.setString(5, obj.getTipo());
                    ps.executeUpdate();
                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        if (chaves.next()) {
                            idUsuario = chaves.getInt(1);
                        }
                    }
                }
                obj.setIdUsuario(idUsuario);

                String sqlPerfil = null;
                if ("ALUNO".equals(obj.getTipo())) {
                    sqlPerfil = sqlAluno;
                } else if ("PROFESSOR".equals(obj.getTipo())) {
                    sqlPerfil = sqlProfessor;
                }
                if (sqlPerfil != null) {
                    try (PreparedStatement ps = conexao.prepareStatement(sqlPerfil)) {
                        ps.setInt(1, idUsuario);
                        ps.executeUpdate();
                    }
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        }
    }

    /**
     * Exclui o usuário e o perfil (aluno/professor) dele, na mesma transação.
     * Se o usuário tiver aulas ou agendamentos, o banco recusa e nada é apagado.
     */
    public void excluirCompleto(int idUsuario) throws SQLException {
        String[] comandos = {
            "DELETE FROM professor_modalidade WHERE id_professor IN "
                + "(SELECT id_professor FROM professor WHERE id_usuario = ?)",
            "DELETE FROM professor WHERE id_usuario = ?",
            "DELETE FROM aluno WHERE id_usuario = ?",
            "DELETE FROM usuario WHERE id_usuario = ?"
        };

        try (Connection conexao = ConexaoFactory.getConexao()) {
            conexao.setAutoCommit(false);
            try {
                for (String sql : comandos) {
                    try (PreparedStatement ps = conexao.prepareStatement(sql)) {
                        ps.setInt(1, idUsuario);
                        ps.executeUpdate();
                    }
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        }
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
