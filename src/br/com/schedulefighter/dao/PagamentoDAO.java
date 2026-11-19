package br.com.schedulefighter.dao;

import br.com.schedulefighter.conexao.ConexaoFactory;
import br.com.schedulefighter.modelo.Pagamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco (tabela pagamento) usando JDBC e PreparedStatement.
 * Aqui acontece a conversão entre objeto Java e registro do banco.
 */
public class PagamentoDAO {

    /** Insere um registro. O id gerado pelo banco é colocado no objeto. */
    public void inserir(Pagamento obj) throws SQLException {
        String sql = "INSERT INTO pagamento (id_agendamento, valor, data_vencimento, data_pagamento, forma_pagamento, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexao = ConexaoFactory.getConexao();
             PreparedStatement ps = conexao.prepareStatement(sql, new String[] {"id_pagamento"})) {
            ps.setInt(1, obj.getIdAgendamento());
            ps.setDouble(2, obj.getValor());
            ps.setObject(3, obj.getDataVencimento());
            if (obj.getDataPagamento() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setObject(4, obj.getDataPagamento());
            }
            ps.setString(5, obj.getFormaPagamento());
            ps.setString(6, obj.getStatus());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    obj.setIdPagamento(chaves.getInt(1));
                }
            }
        }
    }

    /** Consulta todos os registros da tabela. */
    public List<Pagamento> listar() throws SQLException {
        String sql = "SELECT id_pagamento, id_agendamento, valor, data_vencimento, data_pagamento, forma_pagamento, status FROM pagamento ORDER BY id_pagamento";
        List<Pagamento> lista = new ArrayList<>();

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
    public Pagamento buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_pagamento, id_agendamento, valor, data_vencimento, data_pagamento, forma_pagamento, status FROM pagamento WHERE id_pagamento = ?";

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
    private Pagamento montarObjeto(ResultSet rs) throws SQLException {
        Pagamento obj = new Pagamento();
        obj.setIdPagamento(rs.getInt("id_pagamento"));
        obj.setIdAgendamento(rs.getInt("id_agendamento"));
        obj.setValor(rs.getDouble("valor"));
        obj.setDataVencimento(rs.getObject("data_vencimento", LocalDate.class));
        obj.setDataPagamento(rs.getObject("data_pagamento", LocalDate.class));
        obj.setFormaPagamento(rs.getString("forma_pagamento"));
        obj.setStatus(rs.getString("status"));
        return obj;
    }
}
