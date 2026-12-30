package io.github.johnniemattos.petshopcrm.funcionario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela {@code funcionario}.
 */
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

    /** Funcionários ativos, em ordem alfabética. */
    List<Funcionario> findByAtivoTrueOrderByNomeAsc();
}
