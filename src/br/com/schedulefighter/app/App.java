package br.com.schedulefighter.app;

import br.com.schedulefighter.visao.TelaLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do sistema. Execute esta classe para abrir a tela de login.
 */
public class App {

    public static void main(String[] args) {
        try {
            // Usa a aparência normal do Windows em vez da padrão do Java
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se não conseguir, segue com a aparência padrão
        }
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
