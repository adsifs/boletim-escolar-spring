package br.edu.boletim.core;

/**
 * Representa o resultado final do fechamento do boletim de um aluno.
 * Serializado automaticamente para JSON pelo Spring MVC (Jackson).
 */
public class ResultadoBoletim {

    private final String aluno;
    private final double media;
    private final StatusAprovacao status;

    public ResultadoBoletim(String aluno, double media, StatusAprovacao status) {
        this.aluno = aluno;
        this.media = media;
        this.status = status;
    }

    public String getAluno() {
        return aluno;
    }

    public double getMedia() {
        return media;
    }

    public StatusAprovacao getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Boletim{aluno='" + aluno + "', media=" + media + ", status=" + status + "}";
    }
}
