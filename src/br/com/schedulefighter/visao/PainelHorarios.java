package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.AulaDAO;
import br.com.schedulefighter.dao.DisponibilidadeDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aula;
import br.com.schedulefighter.modelo.Disponibilidade;
import br.com.schedulefighter.modelo.Professor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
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
 * Aba do professor: cadastrar, alterar e excluir datas e horários de cada aula (RF05).
 */
public class PainelHorarios extends PainelBase {

    private final AulaDAO aulaDAO = new AulaDAO();
    private final DisponibilidadeDAO disponibilidadeDAO = new DisponibilidadeDAO();
    private final Professor professor;

    private final JComboBox<String> cmbAulas = new JComboBox<>();
    private final DefaultTableModel modelo = VisaoUtil.novoModelo("ID", "Data", "Início", "Fim");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);
    private final JTextField txtData = new JTextField();
    private final JTextField txtInicio = new JTextField();
    private final JTextField txtFim = new JTextField();

    private List<Aula> aulas = new ArrayList<>();
    private List<Disponibilidade> horarios = new ArrayList<>();
    private Disponibilidade selecionado = null;
    private boolean carregando = false;

    public PainelHorarios(Professor professor) {
        this.professor = professor;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Aula:"));
        topo.add(cmbAulas);
        add(topo, BorderLayout.NORTH);

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Data (dd/mm/aaaa):"));
        form.add(txtData);
        form.add(new JLabel("Hora de início (hh:mm):"));
        form.add(txtInicio);
        form.add(new JLabel("Hora de fim (hh:mm):"));
        form.add(txtFim);

        JButton btnNovo = new JButton("Novo horário");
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

        cmbAulas.addActionListener(e -> {
            if (!carregando) {
                carregarHorarios();
            }
        });
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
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
            carregando = true;
            aulas = aulaDAO.listarPorProfessor(professor.getIdProfessor());
            cmbAulas.removeAllItems();
            for (Aula a : aulas) {
                cmbAulas.addItem(a.getTitulo());
            }
            carregando = false;
            carregarHorarios();
        } catch (SQLException e) {
            carregando = false;
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void carregarHorarios() {
        modelo.setRowCount(0);
        horarios = new ArrayList<>();
        limpar();
        int indice = cmbAulas.getSelectedIndex();
        if (indice < 0) {
            return;
        }
        try {
            horarios = disponibilidadeDAO.listarPorAula(aulas.get(indice).getIdAula());
            for (Disponibilidade d : horarios) {
                modelo.addRow(new Object[] {d.getIdDisponibilidade(), VisaoUtil.formatarData(d.getData()),
                    VisaoUtil.formatarHora(d.getHoraInicio()), VisaoUtil.formatarHora(d.getHoraFim())});
            }
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void limpar() {
        selecionado = null;
        tabela.clearSelection();
        txtData.setText("");
        txtInicio.setText("");
        txtFim.setText("");
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0 && linha < horarios.size()) {
            selecionado = horarios.get(linha);
            txtData.setText(VisaoUtil.formatarData(selecionado.getData()));
            txtInicio.setText(VisaoUtil.formatarHora(selecionado.getHoraInicio()));
            txtFim.setText(VisaoUtil.formatarHora(selecionado.getHoraFim()));
        }
    }

    private void salvar() {
        try {
            int indice = cmbAulas.getSelectedIndex();
            if (indice < 0) {
                throw new RegraNegocioException("Cadastre uma aula antes de criar horários.");
            }
            LocalDate data = VisaoUtil.lerData(txtData.getText(), "data");
            LocalTime inicio = VisaoUtil.lerHora(txtInicio.getText(), "hora de início");
            LocalTime fim = VisaoUtil.lerHora(txtFim.getText(), "hora de fim");

            if (data.isBefore(LocalDate.now())) {
                throw new RegraNegocioException("A data não pode estar no passado.");
            }
            if (!fim.isAfter(inicio)) {
                throw new RegraNegocioException("A hora de fim deve ser depois da hora de início.");
            }

            Disponibilidade d = (selecionado == null) ? new Disponibilidade() : selecionado;
            d.setIdAula(aulas.get(indice).getIdAula());
            d.setData(data);
            d.setHoraInicio(inicio);
            d.setHoraFim(fim);

            if (d.getIdDisponibilidade() == 0) {
                disponibilidadeDAO.inserir(d);
            } else {
                disponibilidadeDAO.atualizar(d);
            }
            carregarHorarios();
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void excluir() {
        try {
            int linha = VisaoUtil.linhaSelecionada(tabela);
            Disponibilidade d = horarios.get(linha);
            if (VisaoUtil.confirmar(this, "Excluir o horário de " + VisaoUtil.formatarData(d.getData()) + "?")) {
                disponibilidadeDAO.excluir(d.getIdDisponibilidade());
                carregarHorarios();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
