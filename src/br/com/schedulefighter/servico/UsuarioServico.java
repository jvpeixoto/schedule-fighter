package br.com.schedulefighter.servico;

import br.com.schedulefighter.dao.UsuarioDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Usuario;
import br.com.schedulefighter.util.SenhaUtil;
import br.com.schedulefighter.util.Validador;
import java.sql.SQLException;

/**
 * Regras de negócio de usuários: login (RF01), cadastro (RF01, RN05)
 * e manutenção feita pelo administrador (RF13).
 */
public class UsuarioServico {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /** Confere e-mail e senha. Devolve o usuário se estiver correto. */
    public Usuario autenticar(String email, String senha)
            throws SQLException, RegraNegocioException {
        Validador.obrigatorio(email, "e-mail");
        Validador.obrigatorio(senha, "senha");

        Usuario usuario = usuarioDAO.buscarPorEmail(email.trim().toLowerCase());
        // A senha digitada vira hash e é comparada com o hash guardado no banco
        if (usuario == null || !usuario.getSenha().equals(SenhaUtil.gerarHash(senha))) {
            throw new RegraNegocioException("E-mail ou senha incorretos.");
        }
        return usuario;
    }

    /** Cadastra um novo aluno ou professor. */
    public void cadastrar(String nome, String email, String senha, String telefone, String tipo)
            throws SQLException, RegraNegocioException {
        Validador.obrigatorio(nome, "nome");
        Validador.email(email);
        Validador.senha(senha);

        if (!"ALUNO".equals(tipo) && !"PROFESSOR".equals(tipo)) {
            throw new RegraNegocioException("Escolha o tipo de conta: aluno ou professor.");
        }

        String emailLimpo = email.trim().toLowerCase();
        // RN05: o e-mail é único (o banco também garante isso com UNIQUE)
        if (usuarioDAO.buscarPorEmail(emailLimpo) != null) {
            throw new RegraNegocioException("Já existe uma conta com este e-mail.");
        }

        Usuario usuario = new Usuario(0, nome.trim(), emailLimpo,
                SenhaUtil.gerarHash(senha), telefone.trim(), tipo);
        usuarioDAO.cadastrar(usuario);
    }

    /** Altera nome, e-mail e telefone (usado pelo administrador). */
    public void atualizar(Usuario usuario) throws SQLException, RegraNegocioException {
        Validador.obrigatorio(usuario.getNome(), "nome");
        Validador.email(usuario.getEmail());
        usuario.setNome(usuario.getNome().trim());
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        usuarioDAO.atualizar(usuario);
    }
}
