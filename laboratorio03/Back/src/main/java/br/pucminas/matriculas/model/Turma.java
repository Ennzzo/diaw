package br.pucminas.matriculas.model;

import br.pucminas.matriculas.exception.RegraNegocioException;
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
        return status == StatusTurma.ABERTA && totalInscritos < MAXIMO_ALUNOS;
    }

    public void adicionarInscrito() {
        if (!temVaga()) {
            throw new RegraNegocioException("As matriculas desta disciplina estao encerradas");
        }
        totalInscritos++;
        if (totalInscritos == MAXIMO_ALUNOS) {
            status = StatusTurma.LOTADA;
        }
    }

    public void removerInscrito() {
        totalInscritos--;
        if (status == StatusTurma.LOTADA) {
            status = StatusTurma.ABERTA;
        }
    }

    // no fim do periodo a turma so acontece se tiver o minimo de alunos
    public void fecharPeriodo() {
        status = totalInscritos >= MINIMO_ALUNOS ? StatusTurma.ATIVA : StatusTurma.CANCELADA;
    }
}
