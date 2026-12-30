package io.github.johnniemattos.petshopcrm.produto;

import jakarta.validation.constraints.NotNull;

/**
 * Altera a situação do produto: {@code false} desativa, {@code true} reativa.
 */
public record SituacaoProdutoRequest(

        @NotNull(message = "Informe a situação (ativo: true ou false).")
        Boolean ativo
) {
}
