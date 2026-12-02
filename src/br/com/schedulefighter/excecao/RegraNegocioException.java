package br.com.schedulefighter.excecao;

/**
 * Erro de regra de negócio ou de validação (por exemplo: "horário lotado").
 * A mensagem já é escrita para o usuário final ler na tela.
 */
public class RegraNegocioException extends Exception {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
