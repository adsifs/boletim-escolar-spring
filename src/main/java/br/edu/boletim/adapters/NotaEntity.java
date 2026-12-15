package br.edu.boletim.adapters;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notas")
public class NotaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String aluno;

    private double valor;

    protected NotaEntity() {
        // Construtor padrão exigido pelo JPA
    }

    public NotaEntity(String aluno, double valor) {
        this.aluno = aluno;
        this.valor = valor;
    }

    public Long getId() {
        return id;
    }

    public String getAluno() {
        return aluno;
    }

    public double getValor() {
        return valor;
    }
}
