package io.github.johnniemattos.petshopcrm.pet;

import java.time.LocalDate;

/**
 * Dados de um pet devolvidos pela API.
 */
public record PetResponse(
        Long id,
        Long clienteId,
        String nome,
        String especie,
        String raca,
        String porte,
        LocalDate dataDeNascimento,
        String observacoes,
        boolean ativo
) {

    public static PetResponse de(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getCliente().getId(),
                pet.getNome(),
                pet.getEspecie(),
                pet.getRaca(),
                pet.getPorte(),
                pet.getDataDeNascimento(),
                pet.getObservacoes(),
                pet.isAtivo()
        );
    }
}
