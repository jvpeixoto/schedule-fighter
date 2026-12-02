package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Aula;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela aula) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class AulaDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Aula obj) throws SQLException {
        String sql = "INSERT INTO aula (id_professor, id_modalidade, titulo, descricao, duracao_minutos, valor, max_alunos, ativa) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_aula"})) {
            ps.setInt(1, obj.getIdProfessor());
            ps.setInt(2, obj.getIdModalidade());
            ps.setString(3, obj.getTitulo());
            ps.setString(4, obj.getDescricao());
            ps.setInt(5, obj.getDuracaoMinutos());
            ps.setDouble(6, obj.getValor());
            ps.setInt(7, obj.getMaxAlunos());
            ps.setBoolean(8, obj.isAtiva());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdAula(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Aula> listar() throws SQLException {
        String sql = "SELECT id_aula, id_professor, id_modalidade, titulo, descricao, duracao_minutos, valor, max_alunos, ativa FROM aula ORDER BY id_aula";
        List<Aula> lista = new ArrayList<>();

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
    public Aula buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_aula, id_professor, id_modalidade, titulo, descricao, duracao_minutos, valor, max_alunos, ativa FROM aula WHERE id_aula = ?";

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

    /** Altera os dados de uma aula (o professor da aula não muda). */
    public void atualizar(Aula obj) throws SQLException {
        String sql = "UPDATE aula SET id_modalidade = ?, titulo = ?, descricao = ?, "
                + "duracao_minutos = ?, valor = ?, max_alunos = ?, ativa = ? WHERE id_aula = ?";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, obj.getIdModalidade());
            ps.setString(2, obj.getTitulo());
            ps.setString(3, obj.getDescricao());
            ps.setInt(4, obj.getDuracaoMinutos());
            ps.setDouble(5, obj.getValor());
            ps.setInt(6, obj.getMaxAlunos());
            ps.setBoolean(7, obj.isAtiva());
            ps.setInt(8, obj.getIdAula());
            ps.executeUpdate();
        }
    }

    /** Lista as aulas de um professor. */
    public List<Aula> listarPorProfessor(int idProfessor) throws SQLException {
        String sql = "SELECT id_aula, id_professor, id_modalidade, titulo, descricao, "
                + "duracao_minutos, valor, max_alunos, ativa "
                + "FROM aula WHERE id_professor = ? ORDER BY id_aula";
        List<Aula> lista = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, idProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarObjeto(rs));
                }
            }
        }
        return lista;
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private Aula montarObjeto(ResultSet rs) throws SQLException {
        Aula obj = new Aula();
        obj.setIdAula(rs.getInt("id_aula"));
        obj.setIdProfessor(rs.getInt("id_professor"));
        obj.setIdModalidade(rs.getInt("id_modalidade"));
        obj.setTitulo(rs.getString("titulo"));
        obj.setDescricao(rs.getString("descricao"));
        obj.setDuracaoMinutos(rs.getInt("duracao_minutos"));
        obj.setValor(rs.getDouble("valor"));
        obj.setMaxAlunos(rs.getInt("max_alunos"));
        obj.setAtiva(rs.getBoolean("ativa"));
        return obj;
    }
}
