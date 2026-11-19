package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.ProfessorModalidade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela professor_modalidade) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class ProfessorModalidadeDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(ProfessorModalidade obj) throws SQLException {
        String sql = "INSERT INTO professor_modalidade (id_professor, id_modalidade) VALUES (?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, obj.getIdProfessor());
            ps.setInt(2, obj.getIdModalidade());
            ps.executeUpdate();
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<ProfessorModalidade> listar() throws SQLException {
        String sql = "SELECT id_professor, id_modalidade FROM professor_modalidade ORDER BY id_professor, id_modalidade";
        List<ProfessorModalidade> lista = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarObjeto(rs));
            }
        }
        return lista;
    }

    /** Converte a linha atual do ResultSet em um objeto Java. */
    private ProfessorModalidade montarObjeto(ResultSet rs) throws SQLException {
        ProfessorModalidade obj = new ProfessorModalidade();
        obj.setIdProfessor(rs.getInt("id_professor"));
        obj.setIdModalidade(rs.getInt("id_modalidade"));
        return obj;
    }
}
