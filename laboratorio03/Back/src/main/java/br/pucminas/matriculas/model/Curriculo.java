package br.pucminas.matriculas.model;

import br.pucminas.matriculas.exception.RegraNegocioException;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

// curriculo de um semestre, gerado pela secretaria
@Document("curriculos")
@Getter
@Setter
@NoArgsConstructor
public class Curriculo {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semestre;

    private StatusCurriculo status = StatusCurriculo.EM_PREPARACAO;

    private LocalDateTime criadoEm;

    public void abrirMatriculas() {
        if (status != StatusCurriculo.EM_PREPARACAO) {
            throw new RegraNegocioException("As matrículas deste currículo já foram abertas");
        }
        status = StatusCurriculo.MATRICULAS_ABERTAS;
    }

    public void encerrarMatriculas() {
        if (status != StatusCurriculo.MATRICULAS_ABERTAS) {
            throw new RegraNegocioException("O período de matrículas deste currículo não está aberto");
        }
        status = StatusCurriculo.MATRICULAS_ENCERRADAS;
    }

    public boolean matriculasAbertas() {
        return status == StatusCurriculo.MATRICULAS_ABERTAS;
    }

    public boolean podeEditar() {
        return status == StatusCurriculo.EM_PREPARACAO;
    }
}
