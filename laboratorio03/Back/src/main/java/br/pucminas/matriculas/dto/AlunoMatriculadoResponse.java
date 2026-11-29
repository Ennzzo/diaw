package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.TipoMatricula;

import java.time.LocalDateTime;

public record AlunoMatriculadoResponse(String alunoId, String nome, String matricula, TipoMatricula tipo,
                                       LocalDateTime data) {

    public static AlunoMatriculadoResponse from(Aluno aluno, Matricula matricula) {
        return new AlunoMatriculadoResponse(aluno.getId(), aluno.getNome(), aluno.getMatricula(), matricula.getTipo(),
                matricula.getData());
    }
}
