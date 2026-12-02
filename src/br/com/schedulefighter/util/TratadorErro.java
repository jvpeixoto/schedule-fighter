package br.com.schedulefighter.util;

import java.sql.SQLException;

/**
 * Converte os erros do banco (SQLException) em mensagens fáceis de entender.
 * O PostgreSQL informa o tipo do erro no "SQLState".
 */
public class TratadorErro {

    private TratadorErro() {
    }

    public static String mensagem(SQLException e) {
        String estado = e.getSQLState();
        if (estado == null) {
            return "Não foi possível acessar o banco de dados. Confira a conexão e o driver.";
        }
        switch (estado) {
            case "23505":
                return "Já existe um registro com esse valor (por exemplo, e-mail, nome ou horário repetido).";
            case "23503":
                return "Operação não permitida: este registro está ligado a outros dados "
                        + "(ou aponta para algo que não existe).";
            case "23502":
                return "Falta preencher um campo obrigatório.";
            case "23514":
                return "Algum valor não respeita as regras da tabela (por exemplo, número negativo).";
            case "28P01":
                return "Usuário ou senha do banco incorretos. Confira o ConexaoFactory.";
            case "3D000":
                return "O banco de dados não existe. Confira o nome na URL do ConexaoFactory.";
            case "42P01":
                return "Alguma tabela não existe. Execute o script sql/01_criar_tabelas.sql.";
            case "08001":
            case "08006":
                return "Não foi possível conectar ao servidor. O PostgreSQL está ligado e o driver está na pasta lib?";
            default:
                return "Erro no banco de dados (código " + estado + ").";
        }
    }
}
