package io.github.johnniemattos.petshopcrm.funcionario;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela {@code funcionario}.
 */
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
}
