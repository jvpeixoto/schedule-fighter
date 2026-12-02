package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.ModalidadeDAO;
import br.com.schedulefighter.dao.ProfessorModalidadeDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.modelo.ProfessorModalidade;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do professor: informar e alterar as modalidades que leciona (RF03).
 */
public class PainelMinhasModalidades extends PainelBase {

    private final ModalidadeDAO modalidadeDAO = new ModalidadeDAO();
    private final ProfessorModalidadeDAO professorModalidadeDAO = new ProfessorModalidadeDAO();
    private final Professor professor;

    private final JComboBox<String> cmbModalidades = new JComboBox<>();
    private final DefaultTableModel modelo = VisaoUtil.novoModelo("ID", "Modalidade que eu leciono");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    private List<Modalidade> todas = new ArrayList<>();
    private List<Modalidade> minhas = new ArrayList<>();

    public PainelMinhasModalidades(Professor professor) {
        this.professor = professor;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAdicionar = new JButton("Adicionar");
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Modalidade:"));
        topo.add(cmbModalidades);
        topo.add(btnAdicionar);
        add(topo, BorderLayout.NORTH);

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btnRemover = new JButton("Remover da minha lista");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnRemover);
        add(botoes, BorderLayout.SOUTH);

        btnAdicionar.addActionListener(e -> adicionar());
        btnRemover.addActionListener(e -> remover());
        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            todas = modalidadeDAO.listar();
            minhas = professorModalidadeDAO.listarModalidades(professor.getIdProfessor());

            cmbModalidades.removeAllItems();
            for (Modalidade m : todas) {
                cmbModalidades.addItem(m.getNome());
            }

            modelo.setRowCount(0);
            for (Modalidade m : minhas) {
                modelo.addRow(new Object[] {m.getIdModalidade(), m.getNome()});
            }
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void adicionar() {
        try {
            int indice = cmbModalidades.getSelectedIndex();
            if (indice < 0) {
                throw new RegraNegocioException("Não há modalidades cadastradas. Peça ao administrador.");
            }
            Modalidade escolhida = todas.get(indice);
            for (Modalidade m : minhas) {
                if (m.getIdModalidade() == escolhida.getIdModalidade()) {
                    throw new RegraNegocioException("Você já leciona esta modalidade.");
                }
            }
            professorModalidadeDAO.inserir(
                    new ProfessorModalidade(professor.getIdProfessor(), escolhida.getIdModalidade()));
            atualizar();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void remover() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Modalidade m = minhas.get(linha);
            if (VisaoUtil.confirmar(this, "Remover " + m.getNome() + " da sua lista?")) {
                professorModalidadeDAO.excluir(professor.getIdProfessor(), m.getIdModalidade());
                atualizar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
