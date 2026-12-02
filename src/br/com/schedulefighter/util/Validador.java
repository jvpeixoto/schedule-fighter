package br.com.schedulefighter.util;

import br.com.schedulefighter.excecao.RegraNegocioException;

/**
 * Validações simples de campos. Se algo estiver errado, lança
 * RegraNegocioException com uma mensagem que o usuário entende.
 */
public class Validador {

    private Validador() {
    }

    public static void obrigatorio(String valor, String campo) throws RegraNegocioException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new RegraNegocioException("O campo " + campo + " é obrigatório.");
        }
    }

    public static void email(String valor) throws RegraNegocioException {
        obrigatorio(valor, "e-mail");
        if (!valor.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new RegraNegocioException("E-mail inválido. Exemplo: nome@email.com");
        }
    }

    public static void senha(String valor) throws RegraNegocioException {
        if (valor == null || valor.length() < 6) {
            throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres.");
        }
    }
}
