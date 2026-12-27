package io.github.johnniemattos.petshopcrm.cliente;

import jakarta.validation.constraints.NotNull;

/**
 * Altera a situação do cliente: {@code false} desativa, {@code true} reativa.
 */
public record SituacaoClienteRequest(

        @NotNull(message = "Informe a situação (ativo: true ou false).")
        Boolean ativo
) {
}
