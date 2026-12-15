package br.edu.boletim.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório Spring Data JPA: o Spring gera automaticamente o SQL em tempo de execução.
 */
public interface NotaJpaRepository extends JpaRepository<NotaEntity, Long> {

    List<NotaEntity> findByAluno(String aluno);
}
