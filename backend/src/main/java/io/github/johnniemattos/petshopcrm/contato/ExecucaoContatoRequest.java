package io.github.johnniemattos.petshopcrm.contato;

import jakarta.validation.constraints.NotNull;

/**
 * Resultado de um contato, informado pelo funcionário que o executou.
 *
 * <p>{@code resultado}: {@code realizado}, {@code nao_atendeu} ou {@code cancelado}.
 */
public record ExecucaoContatoRequest(

        @NotNull(message = "O funcionário é obrigatório.")
        Long funcionarioId,

        @NotNull(message = "O resultado é obrigatório.")
        StatusContato resultado,

        String observacoes
) {
}
