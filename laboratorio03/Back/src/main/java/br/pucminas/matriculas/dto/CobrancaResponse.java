package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.ItemCobranca;

import java.time.LocalDateTime;
import java.util.List;

public record CobrancaResponse(String id, String alunoId, String aluno, String matricula, String semestre,
                               List<ItemCobranca> itens, double valorTotal, LocalDateTime atualizadoEm) {

    public static CobrancaResponse from(Cobranca cobranca, Aluno aluno) {
        return new CobrancaResponse(cobranca.getId(), aluno.getId(), aluno.getNome(), aluno.getMatricula(),
                cobranca.getSemestre(), cobranca.getItens(), cobranca.getValorTotal(), cobranca.getAtualizadoEm());
    }
}
