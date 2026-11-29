package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

import java.time.LocalDateTime;

public record MatriculaResponse(String id, String curriculoId, TipoMatricula tipo, StatusMatricula status,
                                LocalDateTime data, TurmaResponse turma) {

    public static MatriculaResponse from(Matricula matricula, TurmaResponse turma) {
        return new MatriculaResponse(matricula.getId(), matricula.getCurriculoId(), matricula.getTipo(),
                matricula.getStatus(), matricula.getData(), turma);
    }
}
