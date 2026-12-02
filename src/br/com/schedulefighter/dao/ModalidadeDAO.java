package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Modalidade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela modalidade) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class ModalidadeDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Modalidade obj) throws SQLException {
        String sql = "INSERT INTO modalidade (nome) VALUES (?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_modalidade"})) {
            ps.setString(1, obj.getNome());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdModalidade(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Modalidade> listar() throws SQLException {
        String sql = "SELECT id_modalidade, nome FROM modalidade ORDER BY id_modalidade";
        List<Modalidade> lista = new ArrayList<>();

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
    public Modalidade buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_modalidade, nome FROM modalidade WHERE id_modalidade = ?";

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

    /** Altera o nome de uma modalidade. */
    public void atualizar(Modalidade obj) throws SQLException {
        String sql = "UPDATE modalidade SET nome = ? WHERE id_modalidade = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, obj.getNome());
            ps.setInt(2, obj.getIdModalidade());
            ps.executeUpdate();
        }
    }

    /** Exclui uma modalidade pelo id. */
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM modalidade WHERE id_modalidade = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Modalidade montarObjeto(ResultSet rs) throws SQLException {
        Modalidade obj = new Modalidade();
        obj.setIdModalidade(rs.getInt("id_modalidade"));
        obj.setNome(rs.getString("nome"));
        return obj;
    }
}
