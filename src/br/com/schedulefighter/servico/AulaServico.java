package br.com.schedulefighter.servico;

import br.com.schedulefighter.dao.AulaDAO;
import br.com.schedulefighter.dao.ProfessorModalidadeDAO;
import br.com.schedulefighter.excecao.RegraNegocioException;
import br.com.schedulefighter.modelo.Aula;
import br.com.schedulefighter.modelo.Modalidade;
import br.com.schedulefighter.util.Validador;
import java.sql.SQLException;

/**
 * Regras de negócio de aulas (RF04, RN04).
 */
public class AulaServico {

    private final AulaDAO aulaDAO = new AulaDAO();
    private final ProfessorModalidadeDAO professorModalidadeDAO = new ProfessorModalidadeDAO();

    /** Valida e grava a aula: insere se for nova, altera se já existir. */
    public void salvar(Aula aula) throws SQLException, RegraNegocioException {
        Validador.obrigatorio(aula.getTitulo(), "título");
        if (aula.getDuracaoMinutos() <= 0) {
            throw new RegraNegocioException("A duração deve ser maior que zero.");
        }
        if (aula.getValor() < 0) {
            throw new RegraNegocioException("O valor não pode ser negativo.");
        }
        if (aula.getMaxAlunos() <= 0) {
            throw new RegraNegocioException("O máximo de alunos deve ser maior que zero.");
        }

        // RN04: o professor só cria aulas em modalidades que ele leciona
        boolean leciona = false;
        for (Modalidade m : professorModalidadeDAO.listarModalidades(aula.getIdProfessor())) {
            if (m.getIdModalidade() == aula.getIdModalidade()) {
                leciona = true;
            }
        }
        if (!leciona) {
            throw new RegraNegocioException("Você só pode criar aulas em modalidades que leciona.");
        }

        aula.setTitulo(aula.getTitulo().trim());
        if (aula.getIdAula() == 0) {
            aulaDAO.inserir(aula);
        } else {
            aulaDAO.atualizar(aula);
        }
    }
}
