package br.edu.boletim.core;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Responsável apenas pelo cálculo e arredondamento de médias.
 * Por não depender de banco de dados nem de rede, é o exemplo ideal de código
 * puro para começar com Testes Unitários.
 */
@Component
public class CalculadoraMedia {

    /**
     * Calcula a média a partir de notas inteiras (ex: 7, 8, 9).
     * O resultado é arredondado para 1 casa decimal.
     */
    public double calcularMedia(int... notas) {
        if (notas == null || notas.length == 0) {
            throw new IllegalArgumentException("Informe pelo menos uma nota.");
        }

        double soma = 0;
        for (int nota : notas) {
            validarNota(nota);
            soma += nota;
        }

        return arredondar(soma / notas.length);
    }

    /**
     * Calcula a média a partir de notas decimais (ex: 7.8, 7.9 -> 7.85 -> 7.9).
     * O resultado é arredondado para 1 casa decimal.
     */
    public double calcularMedia(double... notas) {
        if (notas == null || notas.length == 0) {
            throw new IllegalArgumentException("Informe pelo menos uma nota.");
        }

        double soma = 0;
        for (double nota : notas) {
            validarNota(nota);
            soma += nota;
        }

        return arredondar(soma / notas.length);
    }

    /**
     * Arredonda para 1 casa decimal usando a regra tradicional (HALF_UP):
     * - 7.85 -> 7.9
     * - 7.86 -> 7.9
     * - 7.84 -> 7.8
     */
    public double arredondar(double valor) {
        return BigDecimal.valueOf(valor)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void validarNota(double nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 0 e 10. Valor recebido: " + nota);
        }
    }
}
