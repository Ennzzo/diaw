package br.pucminas.matriculas.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Cobranca")
class CobrancaTest {

    @Test
    @DisplayName("soma o valor de todas as disciplinas")
    void somaItens() {
        Cobranca cobranca = new Cobranca();
        cobranca.setItens(List.of(new ItemCobranca("ES201", 4, 380), new ItemCobranca("ES206", 2, 190)));

        cobranca.calcularTotal();

        assertEquals(570, cobranca.getValorTotal());
    }
}
