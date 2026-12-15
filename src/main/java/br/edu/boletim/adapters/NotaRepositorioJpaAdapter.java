package br.edu.boletim.adapters;

import br.edu.boletim.ports.NotaRepositorio;
import org.springframework.stereotype.Repository;

/**
 * Adaptador que conecta a interface NotaRepositorio ao Spring Data JPA + H2.
 */
@Repository
public class NotaRepositorioJpaAdapter implements NotaRepositorio {

    private final NotaJpaRepository jpaRepository;

    public NotaRepositorioJpaAdapter(NotaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void salvarNotas(String aluno, double... notas) {
        for (double nota : notas) {
            jpaRepository.save(new NotaEntity(aluno, nota));
        }
    }

    @Override
    public double[] buscarNotas(String aluno) {
        return jpaRepository.findByAluno(aluno).stream()
                .mapToDouble(NotaEntity::getValor)
                .toArray();
    }
}
