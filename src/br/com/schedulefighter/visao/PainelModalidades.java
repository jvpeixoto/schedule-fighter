package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.ModalidadeDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.util.Validador;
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
 * Aba do administrador: cadastrar, consultar, alterar e excluir modalidades (RF02).
 */
public class PainelModalidades extends PainelBase {

    private final ModalidadeDAO dao = new ModalidadeDAO();
    private final DefaultTableModel modelo = VisaoUtil.novoModelo("ID", "Nome");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);
    private final JTextField txtNome = new JTextField();

    private List<Modalidade> lista = new ArrayList<>();
    private Modalidade selecionada = null;

    public PainelModalidades() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Nome da modalidade:"));
        form.add(txtNome);

        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);

        JPanel sul = new JPanel(new BorderLayout(5, 5));
        sul.add(form, BorderLayout.CENTER);
        sul.add(botoes, BorderLayout.SOUTH);
        add(sul, BorderLayout.SOUTH);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionada();
            }
        });
        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            lista = dao.listar();
            modelo.setRowCount(0);
            for (Modalidade m : lista) {
                modelo.addRow(new Object[] {m.getIdModalidade(), m.getNome()});
            }
            limpar();
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void limpar() {
        selecionada = null;
        txtNome.setText("");
        tabela.clearSelection();
    }

    private void carregarSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0 && linha < lista.size()) {
            selecionada = lista.get(linha);
            txtNome.setText(selecionada.getNome());
        }
    }

    private void salvar() {
        try {
            Validador.obrigatorio(txtNome.getText(), "nome");
            String nome = txtNome.getText().trim();
            if (selecionada == null) {
                dao.inserir(new Modalidade(0, nome));
            } else {
                selecionada.setNome(nome);
                dao.atualizar(selecionada);
            }
            atualizar();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void excluir() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Modalidade m = lista.get(linha);
            if (VisaoUtil.confirmar(this, "Excluir a modalidade " + m.getNome() + "?")) {
                dao.excluir(m.getIdModalidade());
                atualizar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
