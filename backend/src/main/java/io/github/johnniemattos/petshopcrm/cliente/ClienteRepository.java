package io.github.johnniemattos.petshopcrm.cliente;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela {@code cliente}.
 *
 * <p>As operações básicas (salvar, buscar por id, listar, contar) são herdadas
 * de {@link JpaRepository}; o Spring Data gera a implementação.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /** Indica se existe cliente com o CPF informado. Consulta gerada a partir do nome do método. */
    boolean existsByCpf(String cpf);
}