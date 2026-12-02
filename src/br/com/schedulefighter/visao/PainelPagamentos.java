package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.PagamentoDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Aba do administrador: acompanhar os pagamentos (RF13).
 */
public class PainelPagamentos extends PainelBase {

    private final PagamentoDAO dao = new PagamentoDAO();
    private final DefaultTableModel modelo = VisaoUtil.novoModelo(
            "ID", "Aluno", "Aula", "Valor", "Vencimento", "Pago em", "Forma", "Status");
    private final JTable tabela = VisaoUtil.novaTabela(modelo);

    public PainelPagamentos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btnAtualizar = new JButton("Atualizar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnAtualizar);
        add(botoes, BorderLayout.SOUTH);

        btnAtualizar.addActionListener(e -> atualizar());
        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            List<Object[]> linhas = dao.listarResumo();
            modelo.setRowCount(0);
            for (Object[] linha : linhas) {
                modelo.addRow(VisaoUtil.formatarLinha(linha, 8));
            }
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
