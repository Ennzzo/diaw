package br.pucminas.matriculas.model;

import br.pucminas.matriculas.exception.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Curriculo")
class CurriculoTest {

    @Test
    @DisplayName("comeca em preparacao e pode ser editado")
    void comecaEmPreparacao() {
        Curriculo curriculo = new Curriculo();

        assertTrue(curriculo.podeEditar());
        assertFalse(curriculo.matriculasAbertas());
    }

    @Test
    @DisplayName("abre e depois encerra as matriculas")
    void abreEEncerra() {
        Curriculo curriculo = new Curriculo();

        curriculo.abrirMatriculas();
        assertTrue(curriculo.matriculasAbertas());
        assertFalse(curriculo.podeEditar());

        curriculo.encerrarMatriculas();
        assertEquals(StatusCurriculo.MATRICULAS_ENCERRADAS, curriculo.getStatus());
    }

    @Test
    @DisplayName("nao encerra um periodo que nao foi aberto")
    void naoEncerraSemAbrir() {
        Curriculo curriculo = new Curriculo();

        assertThrows(RegraNegocioException.class, curriculo::encerrarMatriculas);
    }

    @Test
    @DisplayName("nao reabre um periodo encerrado")
    void naoReabre() {
        Curriculo curriculo = new Curriculo();
        curriculo.setStatus(StatusCurriculo.MATRICULAS_ENCERRADAS);

        assertThrows(RegraNegocioException.class, curriculo::abrirMatriculas);
    }
}
