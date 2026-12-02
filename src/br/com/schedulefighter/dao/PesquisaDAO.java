package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pesquisa de aulas disponíveis para o aluno (RF06).
 * Só traz aulas ativas (RN03) e horários que ainda não aconteceram.
 */
public class PesquisaDAO {

    /**
     * Pesquisa horários disponíveis. Os filtros são opcionais:
     * idModalidade 0 = todas; nomeProfessor vazio = todos; data null = qualquer.
     *
     * Cada linha: id do horário, aula, modalidade, professor, data, início, fim,
     * valor, vagas ("ocupadas/máximo") e, por último, o id do professor.
     */
    public List<Object[]> pesquisarAulas(int idModalidade, String nomeProfessor, LocalDate data)
            throws SQLException {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT d.id_disponibilidade, a.titulo, m.nome, u.nome, d.data, d.hora_inicio, d.hora_fim, ");
        sql.append("a.valor, ");
        sql.append("(SELECT COUNT(*) FROM agendamento ag ");
        sql.append("WHERE ag.id_disponibilidade = d.id_disponibilidade AND ag.status <> 'CANCELADO'), ");
        sql.append("a.max_alunos, a.id_professor ");
        sql.append("FROM disponibilidade d ");
        sql.append("JOIN aula a ON a.id_aula = d.id_aula ");
        sql.append("JOIN modalidade m ON m.id_modalidade = a.id_modalidade ");
        sql.append("JOIN professor p ON p.id_professor = a.id_professor ");
        sql.append("JOIN usuario u ON u.id_usuario = p.id_usuario ");
        sql.append("WHERE a.ativa = TRUE ");
        sql.append("AND (d.data > CURRENT_DATE OR (d.data = CURRENT_DATE AND d.hora_inicio > LOCALTIME)) ");

        // Os filtros preenchidos entram no SQL e seus valores vão para a lista de parâmetros
        List<Object> parametros = new ArrayList<>();
        if (idModalidade > 0) {
            sql.append("AND a.id_modalidade = ? ");
            parametros.add(idModalidade);
        }
        if (nomeProfessor != null && !nomeProfessor.trim().isEmpty()) {
            sql.append("AND LOWER(u.nome) LIKE ? ");
            parametros.add("%" + nomeProfessor.trim().toLowerCase() + "%");
        }
        if (data != null) {
            sql.append("AND d.data = ? ");
            parametros.add(data);
        }
        sql.append("ORDER BY d.data, d.hora_inicio");

        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String vagas = rs.getInt(9) + "/" + rs.getInt(10);
                    linhas.add(new Object[] {
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getObject(5, LocalDate.class),
                        rs.getObject(6, LocalTime.class),
                        rs.getObject(7, LocalTime.class),
                        rs.getDouble(8),
                        vagas,
                        rs.getInt(11)
                    });
                }
            }
        }
        return linhas;
    }
}
