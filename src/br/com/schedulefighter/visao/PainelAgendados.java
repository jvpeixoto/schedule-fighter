package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.AgendamentoDAO;
import br.com.schedulefighter.dao.DisponibilidadeDAO;
import br.com.schedulefighter.modelo.Professor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import javax.swing.table.DefaultTableModel;

/**
 * Aba do professor: ver quem está agendado em cada horário (RF11).
 */
public class PainelAgendados extends PainelBase {

    private final DisponibilidadeDAO disponibilidadeDAO = new DisponibilidadeDAO();
    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final Professor professor;

    private final JComboBox<String> cmbHorarios = new JComboBox<>();
    private final DefaultTableModel modelo = VisaoUtil.novoModelo(
            "Aluno", "E-mail", "Telefone", "Agendamento", "Pagamento");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    private List<Object[]> horarios = new ArrayList<>();
    private boolean carregando = false;

    public PainelAgendados(Professor professor) {
        this.professor = professor;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAtualizar = new JButton("Atualizar");
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Horário:"));
        topo.add(cmbHorarios);
        topo.add(btnAtualizar);
        add(topo, BorderLayout.NORTH);

        add(new JScrollPane(tabela), BorderLayout.CENTER);

        cmbHorarios.addActionListener(e -> {
            if (!carregando) {
                carregarAlunos();
            }
        });
        btnAtualizar.addActionListener(e -> atualizar());
        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            carregando = true;
            horarios = disponibilidadeDAO.listarPorProfessor(professor.getIdProfessor());
            cmbHorarios.removeAllItems();
            for (Object[] h : horarios) {
                cmbHorarios.addItem(h[1] + " - " + VisaoUtil.formatarData((LocalDate) h[2])
                        + " " + VisaoUtil.formatarHora((LocalTime) h[3]));
            }
            carregando = false;
            carregarAlunos();
        } catch (SQLException e) {
            carregando = false;
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void carregarAlunos() {
        modelo.setRowCount(0);
        int indice = cmbHorarios.getSelectedIndex();
        if (indice < 0) {
            return;
        }
        try {
            int idDisponibilidade = (Integer) horarios.get(indice)[0];
            for (Object[] linha : agendamentoDAO.listarAlunosDoHorario(idDisponibilidade)) {
                modelo.addRow(VisaoUtil.formatarLinha(linha, 5));
            }
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
