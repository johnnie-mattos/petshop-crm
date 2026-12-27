package io.github.johnniemattos.petshopcrm.contato;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados para agendar um contato manualmente.
 *
 * <p>{@code dataDoContato}: opcional; quando ausente, o dia atual. Não pode estar no passado.
 */
public record ContatoManualRequest(

        @FutureOrPresent(message = "A data do contato não pode estar no passado.")
        LocalDate dataDoContato,

        @Size(max = 200, message = "O motivo deve ter no máximo 200 caracteres.")
        String motivo,

        String observacoes
) {
}
