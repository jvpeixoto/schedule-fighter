package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.AgendamentoDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aluno;
import br.com.schedulefighter.servico.AgendamentoServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do aluno: histórico de agendamentos, cancelamento (RF09)
 * e registro de pagamento (RF10).
 */
public class PainelMeusAgendamentos extends PainelBase {

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final AgendamentoServico servico = new AgendamentoServico();
    private final Aluno aluno;

    private final DefaultTableModel modelo = VisaoUtil.novoModelo(
            "ID", "Aula", "Modalidade", "Professor", "Data", "Início", "Fim",
            "Agendamento", "Valor", "Pagamento");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    private List<Object[]> linhas = new ArrayList<>();

    public PainelMeusAgendamentos(Aluno aluno) {
        this.aluno = aluno;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btnCancelar = new JButton("Cancelar agendamento");
        JButton btnPagar = new JButton("Registrar pagamento");
        JButton btnAtualizar = new JButton("Atualizar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnCancelar);
        botoes.add(btnPagar);
        botoes.add(btnAtualizar);
        add(botoes, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> cancelar());
        btnPagar.addActionListener(e -> pagar());
        btnAtualizar.addActionListener(e -> atualizar());

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            linhas = agendamentoDAO.listarPorAluno(aluno.getIdAluno());
            modelo.setRowCount(0);
            for (Object[] linha : linhas) {
                modelo.addRow(VisaoUtil.formatarLinha(linha, 10));
            }
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void cancelar() {
        try {
            int indice = VisaoUtil.linhaSelecionada(tabela);
            Object[] linha = linhas.get(indice);
            int idAgendamento = (Integer) linha[0];
            String statusAgendamento = (String) linha[7];

            if (VisaoUtil.confirmar(this, "Cancelar o agendamento da aula " + linha[1] + "?")) {
                servico.cancelar(idAgendamento, statusAgendamento);
                atualizar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }

    private void pagar() {
        try {
            int indice = VisaoUtil.linhaSelecionada(tabela);
            Object[] linha = linhas.get(indice);
            int idAgendamento = (Integer) linha[0];
            String statusPagamento = (String) linha[9];

            // Confere antes de perguntar a forma de pagamento
            servico.conferirPodePagar(statusPagamento);

            String[] formas = {"PIX", "CARTAO", "DINHEIRO"};
            Object escolha = JOptionPane.showInputDialog(this, "Forma de pagamento:",
                    "Registrar pagamento", JOptionPane.QUESTION_MESSAGE, null, formas, formas[0]);
            if (escolha != null) {
                servico.registrarPagamento(idAgendamento, statusPagamento, (String) escolha);
                VisaoUtil.info(this, "Pagamento registrado. Seu agendamento está confirmado!");
                atualizar();
            }
        } catch (SQLException | RegraNegocioException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
