package br.com.schedulefighter.visao;

import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Janela de cadastro de novo usuário (aluno ou professor) - RF01.
 */
public class TelaCadastro extends JDialog {

    private final UsuarioServico servico = new UsuarioServico();

    private final JTextField txtNome = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JPasswordField txtSenha = new JPasswordField();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] {"Aluno", "Professor"});

    public TelaCadastro(JFrame pai) {
        super(pai, "Criar conta", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("Telefone:"));
        form.add(txtTelefone);
        form.add(new JLabel("Senha (mín. 6 caracteres):"));
        form.add(txtSenha);
        form.add(new JLabel("Tipo de conta:"));
        form.add(cmbTipo);
        add(form, BorderLayout.CENTER);

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnCadastrar);
        add(botoes, BorderLayout.SOUTH);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnCancelar.addActionListener(e -> dispose());

        setSize(420, 300);
        setLocationRelativeTo(pai);
    }

    private void cadastrar() {
        try {
            String tipo = cmbTipo.getSelectedIndex() == 0 ? "ALUNO" : "PROFESSOR";
            servico.cadastrar(txtNome.getText(), txtEmail.getText(),
                    new String(txtSenha.getPassword()), txtTelefone.getText(), tipo);
            VisaoUtil.info(this, "Conta criada com sucesso! Agora é só entrar.");
            dispose();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
