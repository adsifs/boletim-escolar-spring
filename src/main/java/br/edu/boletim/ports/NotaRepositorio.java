package br.edu.boletim.ports;

/**
 * INTERFACE (Contrato) para persistência de notas.
 */
public interface NotaRepositorio {

    void salvarNotas(String aluno, double... notas);

    double[] buscarNotas(String aluno);
}
