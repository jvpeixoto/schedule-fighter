package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.UsuarioDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Usuario;
import br.com.schedulefighter.servico.UsuarioServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do administrador: consultar, alterar e excluir usuários (RF13).
 * Os usuários se cadastram sozinhos pela tela de login.
 */
public class PainelUsuarios extends PainelBase {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final UsuarioServico servico = new UsuarioServico();
    private final Usuario logado;

    private final DefaultTableModel modelo = VisaoUtil.novoModelo("ID", "Nome", "E-mail", "Telefone", "Tipo");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);
    private final JTextField txtNome = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtTelefone = new JTextField();

    private List<Usuario> lista = new ArrayList<>();
    private Usuario selecionado = null;

    public PainelUsuarios(Usuario logado) {
        this.logado = logado;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("Telefone:"));
        form.add(txtTelefone);

        JButton btnSalvar = new JButton("Salvar alterações");
        JButton btnExcluir = new JButton("Excluir usuário");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);

        JPanel sul = new JPanel(new BorderLayout(5, 5));
        sul.add(form, BorderLayout.CENTER);
        sul.add(botoes, BorderLayout.SOUTH);
        add(sul, BorderLayout.SOUTH);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            lista = dao.listar();
            modelo.setRowCount(0);
            for (Usuario u : lista) {
                modelo.addRow(new Object[] {u.getIdUsuario(), u.getNome(), u.getEmail(),
                    u.getTelefone(), u.getTipo()});
            }
            selecionado = null;
            txtNome.setText("");
            txtEmail.setText("");
            txtTelefone.setText("");
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0 && linha < lista.size()) {
            selecionado = lista.get(linha);
            txtNome.setText(selecionado.getNome());
            txtEmail.setText(selecionado.getEmail());
            txtTelefone.setText(selecionado.getTelefone());
        }
    }

    private void salvar() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Usuario usuario = lista.get(linha);
            usuario.setNome(txtNome.getText());
            usuario.setEmail(txtEmail.getText());
            usuario.setTelefone(txtTelefone.getText().trim());
            servico.atualizar(usuario);
            atualizar();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void excluir() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Usuario usuario = lista.get(linha);
            if (usuario.getIdUsuario() == logado.getIdUsuario()) {
                throw new RegraNegocioException("Você não pode excluir o próprio usuário.");
            }
            if (VisaoUtil.confirmar(this, "Excluir o usuário " + usuario.getNome() + "?")) {
                dao.excluirCompleto(usuario.getIdUsuario());
                atualizar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
