package br.com.schedulefighter.app;

import br.com.schedulefighter.dao.AgendamentoDAO;
import br.com.schedulefighter.dao.AlunoDAO;
import br.com.schedulefighter.dao.AulaDAO;
import br.com.schedulefighter.dao.DisponibilidadeDAO;
import br.com.schedulefighter.dao.ModalidadeDAO;
import br.com.schedulefighter.dao.PagamentoDAO;
import br.com.schedulefighter.dao.ProfessorDAO;
import br.com.schedulefighter.dao.ProfessorModalidadeDAO;
import br.com.schedulefighter.dao.UsuarioDAO;
import br.com.schedulefighter.modelo.Agendamento;
import br.com.schedulefighter.modelo.Aluno;
import br.com.schedulefighter.modelo.Aula;
import br.com.schedulefighter.modelo.Disponibilidade;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.modelo.Pagamento;
import br.com.schedulefighter.modelo.Professor;
import br.com.schedulefighter.modelo.ProfessorModalidade;
import br.com.schedulefighter.modelo.Usuario;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Demonstração da Entrega 3: insere dados de teste e depois consulta,
 * usando os DAOs (JDBC com PreparedStatement).
 *
 * Para rodar de novo, execute antes o script sql/02_limpar_dados.sql,
 * porque o e-mail e o nome da modalidade não podem se repetir.
 */
public class DemoPersistencia {

    public static void main(String[] args) {
        System.out.println("=== Schedule Fighter - Entrega 3: inserção e consulta ===");

        ModalidadeDAO modalidadeDAO = new ModalidadeDAO();
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ProfessorDAO professorDAO = new ProfessorDAO();
        AlunoDAO alunoDAO = new AlunoDAO();
        ProfessorModalidadeDAO profModalidadeDAO = new ProfessorModalidadeDAO();
        AulaDAO aulaDAO = new AulaDAO();
        DisponibilidadeDAO disponibilidadeDAO = new DisponibilidadeDAO();
        AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
        PagamentoDAO pagamentoDAO = new PagamentoDAO();

        try {
            // ---------- INSERÇÃO ----------
            System.out.println();
            System.out.println("--- Inserindo dados de teste ---");

            // O id é 0 porque quem gera o id é o banco (SERIAL).
            // Depois do inserir(), o DAO coloca o id gerado dentro do objeto.
            Modalidade jiuJitsu = new Modalidade(0, "Jiu-Jitsu");
            Modalidade muayThai = new Modalidade(0, "Muay Thai");
            modalidadeDAO.inserir(jiuJitsu);
            modalidadeDAO.inserir(muayThai);

            Usuario usuarioProf = new Usuario(0, "Carlos Silva", "carlos@schedulefighter.com",
                    "hash_exemplo", "45999991111", "PROFESSOR");
            Usuario usuarioAluno = new Usuario(0, "Ana Souza", "ana@schedulefighter.com",
                    "hash_exemplo", "45999992222", "ALUNO");
            usuarioDAO.inserir(usuarioProf);
            usuarioDAO.inserir(usuarioAluno);

            Professor professor = new Professor(0, usuarioProf.getIdUsuario(),
                    "Professor há 10 anos, foco em iniciantes.", "Faixa preta");
            professorDAO.inserir(professor);

            Aluno aluno = new Aluno(0, usuarioAluno.getIdUsuario(),
                    LocalDate.of(2000, 5, 10), "Faixa branca");
            alunoDAO.inserir(aluno);

            // O professor leciona Jiu-Jitsu (relação N:N)
            profModalidadeDAO.inserir(new ProfessorModalidade(
                    professor.getIdProfessor(), jiuJitsu.getIdModalidade()));

            Aula aula = new Aula(0, professor.getIdProfessor(), jiuJitsu.getIdModalidade(),
                    "Jiu-Jitsu para iniciantes", "Fundamentos de solo e defesa pessoal.",
                    60, 50.0, 10, true);
            aulaDAO.inserir(aula);

            Disponibilidade horario = new Disponibilidade(0, aula.getIdAula(),
                    LocalDate.now().plusDays(7), LocalTime.of(19, 0), LocalTime.of(20, 0));
            disponibilidadeDAO.inserir(horario);

            Agendamento agendamento = new Agendamento(0, aluno.getIdAluno(),
                    horario.getIdDisponibilidade(), "PENDENTE", LocalDateTime.now());
            agendamentoDAO.inserir(agendamento);

            // Pagamento ainda não pago: data e forma de pagamento ficam null
            Pagamento pagamento = new Pagamento(0, agendamento.getIdAgendamento(),
                    aula.getValor(), horario.getData(), null, null, "PENDENTE");
            pagamentoDAO.inserir(pagamento);

            System.out.println("Dados inseridos com sucesso.");

            // ---------- CONSULTA ----------
            System.out.println();
            System.out.println("--- Consultando: listar() ---");
            mostrar("Modalidades", modalidadeDAO.listar());
            mostrar("Usuários", usuarioDAO.listar());
            mostrar("Professores", professorDAO.listar());
            mostrar("Alunos", alunoDAO.listar());
            mostrar("Professor x Modalidade", profModalidadeDAO.listar());
            mostrar("Aulas", aulaDAO.listar());
            mostrar("Disponibilidades", disponibilidadeDAO.listar());
            mostrar("Agendamentos", agendamentoDAO.listar());
            mostrar("Pagamentos", pagamentoDAO.listar());

            System.out.println();
            System.out.println("--- Consultando: buscarPorId() ---");
            Aula encontrada = aulaDAO.buscarPorId(aula.getIdAula());
            System.out.println("Aula " + aula.getIdAula() + ": " + encontrada);

            Aula inexistente = aulaDAO.buscarPorId(9999);
            if (inexistente == null) {
                System.out.println("Aula 9999: não encontrada (retornou null).");
            }

        } catch (SQLException e) {
            System.out.println("Falha ao acessar o banco de dados.");
            System.out.println("Motivo: " + traduzirErro(e));
            System.out.println("Detalhe: " + e.getMessage());
        }
    }

    private static void mostrar(String titulo, java.util.List<?> lista) {
        System.out.println(titulo + " (" + lista.size() + "):");
        for (Object item : lista) {
            System.out.println("  " + item);
        }
    }

    /** Converte o código SQLState do PostgreSQL em uma mensagem fácil de entender. */
    private static String traduzirErro(SQLException e) {
        String estado = e.getSQLState();
        if (estado == null) {
            return "Erro ao se comunicar com o banco.";
        }
        switch (estado) {
            case "23505":
                return "Já existe um registro com esse valor (e-mail ou nome de modalidade repetido). "
                        + "Se você já rodou a demonstração, execute sql/02_limpar_dados.sql e tente de novo.";
            case "23503":
                return "Esse registro depende de outro que não existe (chave estrangeira).";
            case "23514":
                return "Algum valor não respeita as regras da tabela (por exemplo, valor negativo).";
            case "23502":
                return "Falta preencher um campo obrigatório.";
            case "28P01":
                return "Usuário ou senha do banco incorretos. Confira o ConexaoFactory.";
            case "3D000":
                return "O banco schedule_fighter não existe.";
            case "42P01":
                return "Alguma tabela não existe. Execute o script sql/01_criar_tabelas.sql.";
            case "08001":
            case "08006":
                return "Não foi possível conectar ao servidor. O PostgreSQL está ligado?";
            default:
                return "Erro do banco de dados (código " + estado + ").";
        }
    }
}
