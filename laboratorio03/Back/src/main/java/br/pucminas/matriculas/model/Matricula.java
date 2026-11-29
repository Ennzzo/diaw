package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("matriculas")
@Getter
@Setter
@NoArgsConstructor
public class Matricula {

    @Id
    private String id;

    private String alunoId;

    private String turmaId;

    private String curriculoId;

    private TipoMatricula tipo;

    private StatusMatricula status = StatusMatricula.ATIVA;

    private LocalDateTime data;

    public boolean ativa() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public void cancelar() {
        throw new UnsupportedOperationException("Nao implementado");
    }
}
