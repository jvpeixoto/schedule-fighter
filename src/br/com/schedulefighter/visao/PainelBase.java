package br.com.schedulefighter.visao;

import javax.swing.JPanel;

/**
 * Base de todas as abas. O método atualizar() recarrega os dados do banco
 * e é chamado sempre que a aba é aberta.
 */
public abstract class PainelBase extends JPanel {

    public abstract void atualizar();
}
