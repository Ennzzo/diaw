package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;

public record TurmaResponse(String id, String curriculoId, String disciplinaId, String codigo, String disciplina,
                            int creditos, String cursoId, String professorId, String professor,
                            int totalInscritos, int vagas, StatusTurma status) {

    public static TurmaResponse from(Turma turma, Disciplina disciplina, Professor professor) {
        return new TurmaResponse(turma.getId(), turma.getCurriculoId(), disciplina.getId(), disciplina.getCodigo(),
                disciplina.getNome(), disciplina.getCreditos(), disciplina.getCursoId(), professor.getId(),
                professor.getNome(), turma.getTotalInscritos(), Turma.MAXIMO_ALUNOS - turma.getTotalInscritos(),
                turma.getStatus());
    }
}
