package io.github.johnniemattos.petshopcrm.pet;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados recebidos pela API para cadastrar um pet.
 *
 * <p>Nenhum campo é obrigatório (docs/dicionario-de-dados.md, seção 3):
 * o cadastro não é bloqueado por informação ausente.
 * Data no formato AAAA-MM-DD (ex.: 2023-05-10).
 */
public record PetRequest(

        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @Size(max = 50, message = "A espécie deve ter no máximo 50 caracteres.")
        String especie,

        @Size(max = 80, message = "A raça deve ter no máximo 80 caracteres.")
        String raca,

        @Size(max = 20, message = "O porte deve ter no máximo 20 caracteres.")
        String porte,

        @PastOrPresent(message = "A data de nascimento não pode estar no futuro.")
        LocalDate dataDeNascimento,

        String observacoes
) {
}
