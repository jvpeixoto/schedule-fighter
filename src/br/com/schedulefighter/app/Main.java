package br.com.schedulefighter.app;

import br.com.schedulefighter.conexao.ConexaoFactory;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Demonstração da conexão com o banco (Entrega 2).
 */
public class Main {

    public static void main(String[] args) {
        try (Connection conexao = ConexaoFactory.getConexao()) {
            System.out.println("Conexão realizada com sucesso!");
            System.out.println("Banco: " + conexao.getCatalog());
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao banco de dados.");
            System.out.println("Confira se o PostgreSQL está ligado, se o banco "
                    + "schedule_fighter existe e se usuário e senha estão corretos.");
            System.out.println("Detalhe: " + e.getMessage());
        }
    }
}
