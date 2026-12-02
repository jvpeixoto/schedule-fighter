package br.com.schedulefighter.visao;

import br.com.schedulefighter.dao.AlunoDAO;
import br.com.schedulefighter.dao.ProfessorDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aluno;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.Component;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Janela principal. As abas mudam conforme o tipo do usuário:
 * administrador, professor ou aluno.
 */
public class TelaPrincipal extends JFrame {

    private final JTabbedPane abas = new JTabbedPane();

    public TelaPrincipal(Usuario usuario) throws SQLException, RegraNegocioException {
        super("Schedule Fighter - " + usuario.getNome() + " (" + usuario.getTipo() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        montarAbas(usuario);

        JLabel lblUsuario = new JLabel("Logado como: " + usuario.getNome() + " (" + usuario.getTipo() + ")");
        JButton btnSair = new JButton("Sair");
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topo.add(lblUsuario, BorderLayout.WEST);
        topo.add(btnSair, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });

        // Quando o usuário troca de aba, os dados dela são recarregados do banco
        abas.addChangeListener(e -> {
            Component aba = abas.getSelectedComponent();
            if (aba instanceof PainelBase) {
                ((PainelBase) aba).atualizar();
            }
        });

        setSize(1050, 620);
        setLocationRelativeTo(null);
    }

    private void montarAbas(Usuario usuario) throws SQLException, RegraNegocioException {
        String tipo = usuario.getTipo();

        if ("ADMIN".equals(tipo)) {
            abas.addTab("Modalidades", new PainelModalidades());
            abas.addTab("Usuários", new PainelUsuarios(usuario));
            abas.addTab("Pagamentos", new PainelPagamentos());

        } else if ("PROFESSOR".equals(tipo)) {
            Professor professor = new ProfessorDAO().buscarPorIdUsuario(usuario.getIdUsuario());
            if (professor == null) {
                throw new RegraNegocioException("Perfil de professor não encontrado para este usuário.");
            }
            abas.addTab("Meu perfil", new PainelPerfilProfessor(professor, usuario));
            abas.addTab("Minhas modalidades", new PainelMinhasModalidades(professor));
            abas.addTab("Minhas aulas", new PainelAulas(professor));
            abas.addTab("Horários", new PainelHorarios(professor));
            abas.addTab("Alunos agendados", new PainelAgendados(professor));

        } else if ("ALUNO".equals(tipo)) {
            Aluno aluno = new AlunoDAO().buscarPorIdUsuario(usuario.getIdUsuario());
            if (aluno == null) {
                throw new RegraNegocioException("Perfil de aluno não encontrado para este usuário.");
            }
            abas.addTab("Pesquisar aulas", new PainelPesquisaAulas(aluno));
            abas.addTab("Meus agendamentos", new PainelMeusAgendamentos(aluno));

        } else {
            throw new RegraNegocioException("Tipo de usuário desconhecido: " + tipo);
        }
    }
}
