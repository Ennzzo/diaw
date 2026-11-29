package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// disciplina oferecida no curriculo de um semestre, com o professor que vai dar a aula
@Document("turmas")
@Getter
@Setter
@NoArgsConstructor
public class Turma {

    public static final int MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;

    private String curriculoId;

    private String disciplinaId;

    private String professorId;

    private int totalInscritos;

    private StatusTurma status = StatusTurma.ABERTA;

    public boolean temVaga() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public void adicionarInscrito() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public void removerInscrito() {
        throw new UnsupportedOperationException("Nao implementado");
    }

    public void fecharPeriodo() {
        throw new UnsupportedOperationException("Nao implementado");
    }
}
