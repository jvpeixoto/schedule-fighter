package br.com.schedulefighter.visao;

import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.util.TratadorErro;
import java.awt.Component;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Métodos auxiliares usados pelas telas: mensagens, tabelas e leitura de campos.
 */
public class VisaoUtil {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private VisaoUtil() {
    }

    // ---------------------------------------------------------------- mensagens

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Schedule Fighter", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        int resposta = JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    /** Mostra o erro certo: erro de banco vira mensagem amigável; regra de negócio já vem pronta. */
    public static void tratarErro(Component pai, Exception e) {
        if (e instanceof SQLException) {
            erro(pai, TratadorErro.mensagem((SQLException) e));
        } else {
            erro(pai, e.getMessage());
        }
    }

    // ---------------------------------------------------------------- tabelas

    /** Cria o modelo de uma tabela cujas células não podem ser editadas à mão. */
    public static DefaultTableModel novoModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static JTable novaTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowHeight(24);
        return tabela;
    }

    /** Devolve o número da linha selecionada ou avisa o usuário se não houver. */
    public static int linhaSelecionada(JTable tabela) throws RegraNegocioException {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new RegraNegocioException("Selecione uma linha na tabela.");
        }
        return linha;
    }

    /**
     * Prepara uma linha para aparecer na tabela: formata datas, horas,
     * valores em dinheiro e boolean. Usa só as primeiras "quantidade" colunas.
     */
    public static Object[] formatarLinha(Object[] linha, int quantidade) {
        Object[] saida = new Object[quantidade];
        for (int i = 0; i < quantidade; i++) {
            Object valor = linha[i];
            if (valor == null) {
                saida[i] = "";
            } else if (valor instanceof LocalDate) {
                saida[i] = formatarData((LocalDate) valor);
            } else if (valor instanceof LocalTime) {
                saida[i] = formatarHora((LocalTime) valor);
            } else if (valor instanceof Double) {
                saida[i] = formatarValor((Double) valor);
            } else if (valor instanceof Boolean) {
                saida[i] = ((Boolean) valor) ? "Sim" : "Não";
            } else {
                saida[i] = valor;
            }
        }
        return saida;
    }

    // ---------------------------------------------------------------- formatação

    public static String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    public static String formatarHora(LocalTime hora) {
        return hora.format(FORMATO_HORA);
    }

    public static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    // ---------------------------------------------------------------- leitura de campos

    public static LocalDate lerData(String texto, String campo) throws RegraNegocioException {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida em " + campo + ". Use o formato dd/mm/aaaa.");
        }
    }

    public static LocalTime lerHora(String texto, String campo) throws RegraNegocioException {
        try {
            return LocalTime.parse(texto.trim(), FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Hora inválida em " + campo + ". Use o formato hh:mm.");
        }
    }

    public static int lerInteiro(String texto, String campo) throws RegraNegocioException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("O campo " + campo + " precisa ser um número inteiro.");
        }
    }

    /** Aceita vírgula ou ponto como separador decimal (50,00 ou 50.00). */
    public static double lerDecimal(String texto, String campo) throws RegraNegocioException {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("O campo " + campo + " precisa ser um número (exemplo: 50,00).");
        }
    }
}
