package io.github.johnniemattos.petshopcrm.pet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela {@code pet}.
 */
public interface PetRepository extends JpaRepository<Pet, Long> {

    /** Pets de um cliente, em ordem de cadastro. Consulta gerada a partir do nome do método. */
    List<Pet> findByClienteIdOrderByIdAsc(Long clienteId);
}
