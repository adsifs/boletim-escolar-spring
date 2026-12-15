package br.edu.boletim.unitario;

import br.edu.boletim.core.CalculadoraMedia;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * PASSO 1: Teste Unitário puro (sem Spring, sem banco).
 */
class CalculadoraMediaTest {

    private final CalculadoraMedia calculadora = new CalculadoraMedia();

    @Test
    void deveCalcularMediaDeValoresInteiros() {
        assertEquals(8.0, calculadora.calcularMedia(7, 8, 9));
    }

    @Test
    void deveArredondarMediaDeInteirosComDizima() {
        assertEquals(7.7, calculadora.calcularMedia(7, 8, 8));
    }

    @Test
    void deveArredondar7Ponto85Para7Ponto9() {
        assertEquals(7.9, calculadora.calcularMedia(7.8, 7.9));
    }

    @Test
    void deveArredondar7Ponto86Para7Ponto9() {
        assertEquals(7.9, calculadora.calcularMedia(7.82, 7.90));
    }

    @Test
    void deveArredondar7Ponto84Para7Ponto8() {
        assertEquals(7.8, calculadora.calcularMedia(7.80, 7.88));
    }

    @Test
    void deveLancarErroQuandoNotaForInvalida() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularMedia(11.0, 8.0));
    }
}
