package br.com.schedulefighter.conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre a conexão com o banco PostgreSQL usando JDBC.
 * Troque USUARIO e SENHA pelos dados do seu PostgreSQL.
 */
public class ConexaoFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/schedule-fighterPOO";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "coloque_sua_senha_aqui";

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
