package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.AulaDAO;
import br.com.schedulefighter.dao.ModalidadeDAO;
import br.com.schedulefighter.dao.ProfessorModalidadeDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aula;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.servico.AulaServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do professor: cadastrar, consultar, alterar e desativar aulas (RF04).
 * Para desativar uma aula, desmarque "Aula ativa" e salve.
 */
public class PainelAulas extends PainelBase {

    private final AulaDAO aulaDAO = new AulaDAO();
    private final ModalidadeDAO modalidadeDAO = new ModalidadeDAO();
    private final ProfessorModalidadeDAO professorModalidadeDAO = new ProfessorModalidadeDAO();
    private final AulaServico servico = new AulaServico();
    private final Professor professor;

    private final DefaultTableModel modelo = VisaoUtil.novoModelo(
            "ID", "Título", "Modalidade", "Duração (min)", "Valor", "Máx. alunos", "Ativa");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    private final JComboBox<String> cmbModalidade = new JComboBox<>();
    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtDescricao = new JTextField();
    private final JTextField txtDuracao = new JTextField();
    private final JTextField txtValor = new JTextField();
    private final JTextField txtMax = new JTextField();
    private final JCheckBox chkAtiva = new JCheckBox("Aula ativa", true);

    private List<Aula> aulas = new ArrayList<>();
    private List<Modalidade> todasModalidades = new ArrayList<>();
    private List<Modalidade> minhasModalidades = new ArrayList<>();
    private Aula selecionada = null;

    public PainelAulas(Professor professor) {
        this.professor = professor;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Modalidade:"));
        form.add(cmbModalidade);
        form.add(new JLabel("Título:"));
        form.add(txtTitulo);
        form.add(new JLabel("Descrição:"));
        form.add(txtDescricao);
        form.add(new JLabel("Duração (minutos):"));
        form.add(txtDuracao);
        form.add(new JLabel("Valor (R$):"));
        form.add(txtValor);
        form.add(new JLabel("Máximo de alunos:"));
        form.add(txtMax);
        form.add(new JLabel(""));
        form.add(chkAtiva);

        JButton btnNovo = new JButton("Nova aula");
        JButton btnSalvar = new JButton("Salvar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);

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

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            todasModalidades = modalidadeDAO.listar();
            minhasModalidades = professorModalidadeDAO.listarModalidades(professor.getIdProfessor());
            aulas = aulaDAO.listarPorProfessor(professor.getIdProfessor());

            cmbModalidade.removeAllItems();
            for (Modalidade m : minhasModalidades) {
                cmbModalidade.addItem(m.getNome());
            }

            modelo.setRowCount(0);
            for (Aula a : aulas) {
                modelo.addRow(VisaoUtil.formatarLinha(new Object[] {
                    a.getIdAula(), a.getTitulo(), nomeModalidade(a.getIdModalidade()),
                    a.getDuracaoMinutos(), a.getValor(), a.getMaxAlunos(), a.isAtiva()}, 7));
            }
            limpar();
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private String nomeModalidade(int idModalidade) {
        for (Modalidade m : todasModalidades) {
            if (m.getIdModalidade() == idModalidade) {
                return m.getNome();
            }
        }
        return "?";
    }

    private void limpar() {
        selecionada = null;
        tabela.clearSelection();
        txtTitulo.setText("");
        txtDescricao.setText("");
        txtDuracao.setText("");
        txtValor.setText("");
        txtMax.setText("");
        chkAtiva.setSelected(true);
        if (cmbModalidade.getItemCount() > 0) {
            cmbModalidade.setSelectedIndex(0);
        }
    }

    private void carregarSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= aulas.size()) {
            return;
        }
        selecionada = aulas.get(linha);
        txtTitulo.setText(selecionada.getTitulo());
        txtDescricao.setText(selecionada.getDescricao() == null ? "" : selecionada.getDescricao());
        txtDuracao.setText(String.valueOf(selecionada.getDuracaoMinutos()));
        txtValor.setText(String.valueOf(selecionada.getValor()));
        txtMax.setText(String.valueOf(selecionada.getMaxAlunos()));
        chkAtiva.setSelected(selecionada.isAtiva());

        // Seleciona no combo a modalidade da aula (se o professor ainda a leciona)
        cmbModalidade.setSelectedIndex(-1);
        for (int i = 0; i < minhasModalidades.size(); i++) {
            if (minhasModalidades.get(i).getIdModalidade() == selecionada.getIdModalidade()) {
                cmbModalidade.setSelectedIndex(i);
            }
        }
    }

    private void salvar() {
        try {
            int indice = cmbModalidade.getSelectedIndex();
            if (indice < 0) {
                throw new RegraNegocioException(
                        "Escolha uma modalidade. Se a lista estiver vazia, cadastre antes em 'Minhas modalidades'.");
            }
            Modalidade modalidade = minhasModalidades.get(indice);
            int duracao = VisaoUtil.lerInteiro(txtDuracao.getText(), "duração");
            double valor = VisaoUtil.lerDecimal(txtValor.getText(), "valor");
            int maximo = VisaoUtil.lerInteiro(txtMax.getText(), "máximo de alunos");

            Aula aula = (selecionada == null) ? new Aula() : selecionada;
            aula.setIdProfessor(professor.getIdProfessor());
            aula.setIdModalidade(modalidade.getIdModalidade());
            aula.setTitulo(txtTitulo.getText());
            aula.setDescricao(txtDescricao.getText().trim());
            aula.setDuracaoMinutos(duracao);
            aula.setValor(valor);
            aula.setMaxAlunos(maximo);
            aula.setAtiva(chkAtiva.isSelected());

            servico.salvar(aula);
            atualizar();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
