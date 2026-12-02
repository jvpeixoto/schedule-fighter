package br.com.schedulefighter.visao;

import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Usuario;
import br.com.schedulefighter.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Tela inicial: login por e-mail e senha (RF01).
 */
public class TelaLogin extends JFrame {

    private final UsuarioServico servico = new UsuarioServico();
    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtSenha = new JPasswordField();

    public TelaLogin() {
        super("Schedule Fighter - Entrar");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Schedule Fighter", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(24f));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("Senha:"));
        form.add(txtSenha);
        add(form, BorderLayout.CENTER);

        JButton btnEntrar = new JButton("Entrar");
        JButton btnCadastrar = new JButton("Criar conta");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botoes.add(btnCadastrar);
        botoes.add(btnEntrar);
        add(botoes, BorderLayout.SOUTH);

        btnEntrar.addActionListener(e -> entrar());
        txtSenha.addActionListener(e -> entrar());
        btnCadastrar.addActionListener(e -> new TelaCadastro(this).setVisible(true));
        getRootPane().setDefaultButton(btnEntrar);

        setSize(420, 250);
        setLocationRelativeTo(null);
    }

    private void entrar() {
        try {
            Usuario usuario = servico.autenticar(txtEmail.getText(), new String(txtSenha.getPassword()));
            TelaPrincipal principal = new TelaPrincipal(usuario);
            principal.setVisible(true);
            dispose();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
