package br.pucminas.matriculas.model;

import br.pucminas.matriculas.exception.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Turma")
class TurmaTest {

    @Test
    @DisplayName("encerra as matriculas quando chega a 60 alunos")
    void lotaComSessentaAlunos() {
        Turma turma = new Turma();
        for (int i = 0; i < Turma.MAXIMO_ALUNOS; i++) {
            turma.adicionarInscrito();
        }

        assertEquals(StatusTurma.LOTADA, turma.getStatus());
        assertFalse(turma.temVaga());
        assertThrows(RegraNegocioException.class, turma::adicionarInscrito);
    }

    @Test
    @DisplayName("volta a aceitar matriculas quando um aluno cancela")
    void reabreAoCancelar() {
        Turma turma = new Turma();
        turma.setTotalInscritos(Turma.MAXIMO_ALUNOS);
        turma.setStatus(StatusTurma.LOTADA);

        turma.removerInscrito();

        assertEquals(StatusTurma.ABERTA, turma.getStatus());
        assertEquals(59, turma.getTotalInscritos());
    }

    @Test
    @DisplayName("fica ativa no fim do periodo com 3 alunos")
    void ativaComTresAlunos() {
        Turma turma = new Turma();
        turma.setTotalInscritos(3);

        turma.fecharPeriodo();

        assertEquals(StatusTurma.ATIVA, turma.getStatus());
    }

    @Test
    @DisplayName("e cancelada no fim do periodo com menos de 3 alunos")
    void cancelaComDoisAlunos() {
        Turma turma = new Turma();
        turma.setTotalInscritos(2);

        turma.fecharPeriodo();

        assertEquals(StatusTurma.CANCELADA, turma.getStatus());
    }

    @Test
    @DisplayName("nao aceita matricula depois do fim do periodo")
    void semVagaDepoisDeAtiva() {
        Turma turma = new Turma();
        turma.setStatus(StatusTurma.ATIVA);

        assertFalse(turma.temVaga());
    }
}
