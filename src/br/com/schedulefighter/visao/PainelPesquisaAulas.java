package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.ModalidadeDAO;
import br.com.schedulefighter.dao.PesquisaDAO;
import br.com.schedulefighter.dao.ProfessorDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aluno;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.modelo.Pagamento;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.servico.AgendamentoServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do aluno: pesquisar aulas por modalidade, professor e data (RF06),
 * agendar um horário (RF07, RF08) e consultar o perfil do professor (RF12).
 */
public class PainelPesquisaAulas extends PainelBase {

    private final PesquisaDAO pesquisaDAO = new PesquisaDAO();
    private final ModalidadeDAO modalidadeDAO = new ModalidadeDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final AgendamentoServico agendamentoServico = new AgendamentoServico();
    private final Aluno aluno;

    private final JComboBox<String> cmbModalidade = new JComboBox<>();
    private final JTextField txtProfessor = new JTextField(12);
    private final JTextField txtData = new JTextField(8);
    private final DefaultTableModel modelo = VisaoUtil.novoModelo(
            "ID", "Aula", "Modalidade", "Professor", "Data", "Início", "Fim", "Valor", "Vagas");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    private List<Modalidade> modalidades = new ArrayList<>();
    private List<Object[]> resultados = new ArrayList<>();

    public PainelPesquisaAulas(Aluno aluno) {
        this.aluno = aluno;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnPesquisar = new JButton("Pesquisar");
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Modalidade:"));
        filtros.add(cmbModalidade);
        filtros.add(new JLabel("Professor:"));
        filtros.add(txtProfessor);
        filtros.add(new JLabel("Data (dd/mm/aaaa):"));
        filtros.add(txtData);
        filtros.add(btnPesquisar);
        add(filtros, BorderLayout.NORTH);

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btnAgendar = new JButton("Agendar horário selecionado");
        JButton btnProfessor = new JButton("Ver perfil do professor");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnAgendar);
        botoes.add(btnProfessor);
        add(botoes, BorderLayout.SOUTH);

        btnPesquisar.addActionListener(e -> pesquisar());
        btnAgendar.addActionListener(e -> agendar());
        btnProfessor.addActionListener(e -> verProfessor());

        atualizar();
    }

    /** Recarrega as modalidades do filtro e refaz a pesquisa. */
    @Override
    public void atualizar() {
        try {
            modalidades = modalidadeDAO.listar();
            cmbModalidade.removeAllItems();
            cmbModalidade.addItem("Todas");
            for (Modalidade m : modalidades) {
                cmbModalidade.addItem(m.getNome());
            }
            pesquisar();
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void pesquisar() {
        try {
            int idModalidade = 0;
            int indice = cmbModalidade.getSelectedIndex();
            if (indice > 0) {
                idModalidade = modalidades.get(indice - 1).getIdModalidade();
            }

            LocalDate data = null;
            if (!txtData.getText().trim().isEmpty()) {
                data = VisaoUtil.lerData(txtData.getText(), "data");
            }

            resultados = pesquisaDAO.pesquisarAulas(idModalidade, txtProfessor.getText(), data);
            modelo.setRowCount(0);
            for (Object[] linha : resultados) {
                modelo.addRow(VisaoUtil.formatarLinha(linha, 9));
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void agendar() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Object[] escolhida = resultados.get(linha);
            int idDisponibilidade = (Integer) escolhida[0];

            if (VisaoUtil.confirmar(this, "Agendar a aula " + escolhida[1] + " em "
                    + VisaoUtil.formatarData((LocalDate) escolhida[4]) + "?")) {
                Pagamento pagamento = agendamentoServico.agendar(aluno, idDisponibilidade);
                VisaoUtil.info(this, "Agendamento realizado! Pagamento pendente de "
                        + VisaoUtil.formatarValor(pagamento.getValor())
                        + ". Você pode pagar na aba 'Meus agendamentos'.");
                pesquisar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void verProfessor() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Object[] escolhida = resultados.get(linha);
            int idProfessor = (Integer) escolhida[9];

            Professor professor = professorDAO.buscarPorId(idProfessor);
            if (professor == null) {
                throw new RegraNegocioException("Professor não encontrado.");
            }
            String graduacao = professor.getGraduacao() == null || professor.getGraduacao().isEmpty()
                    ? "não informada" : professor.getGraduacao();
            String biografia = professor.getBiografia() == null || professor.getBiografia().isEmpty()
                    ? "não informada" : professor.getBiografia();

            VisaoUtil.info(this, "Professor: " + escolhida[3]
                    + "\nGraduação: " + graduacao
                    + "\nBiografia: " + biografia);
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
