package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.ProfessorDAO;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Aba do professor: manter o próprio perfil, com biografia e graduação (RF12).
 */
public class PainelPerfilProfessor extends PainelBase {

    private final ProfessorDAO dao = new ProfessorDAO();
    private final Professor professor;
    private final JTextField txtGraduacao = new JTextField();
    private final JTextArea txtBiografia = new JTextArea(6, 30);

    public PainelPerfilProfessor(Professor professor, Usuario usuario) {
        this.professor = professor;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Professor: " + usuario.getNome() + " (" + usuario.getEmail() + ")"),
                BorderLayout.NORTH);

        txtBiografia.setLineWrap(true);
        txtBiografia.setWrapStyleWord(true);

        JPanel graduacao = new JPanel(new GridLayout(0, 2, 5, 5));
        graduacao.add(new JLabel("Graduação (ex.: faixa preta):"));
        graduacao.add(txtGraduacao);

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(graduacao, BorderLayout.NORTH);
        JPanel bio = new JPanel(new BorderLayout(5, 5));
        bio.add(new JLabel("Biografia:"), BorderLayout.NORTH);
        bio.add(new JScrollPane(txtBiografia), BorderLayout.CENTER);
        centro.add(bio, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JButton btnSalvar = new JButton("Salvar perfil");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        add(botoes, BorderLayout.SOUTH);

        btnSalvar.addActionListener(e -> salvar());
        atualizar();
    }

    @Override
    public void atualizar() {
        txtGraduacao.setText(professor.getGraduacao() == null ? "" : professor.getGraduacao());
        txtBiografia.setText(professor.getBiografia() == null ? "" : professor.getBiografia());
    }

    private void salvar() {
        try {
            professor.setGraduacao(txtGraduacao.getText().trim());
            professor.setBiografia(txtBiografia.getText().trim());
            dao.atualizar(professor);
            VisaoUtil.info(this, "Perfil salvo com sucesso.");
        } catch (SQLException e) {
            VisaoUtil.tratarErro(this, e);
        }
    }
}
