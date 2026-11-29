package br.pucminas.matriculas.model;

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
        throw new UnsupportedOperationException("Nao implementado");
    }

    public void encerrarMatriculas() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public boolean matriculasAbertas() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public boolean podeEditar() {
        throw new UnsupportedOperationException("Nao implementado");
    }
}
