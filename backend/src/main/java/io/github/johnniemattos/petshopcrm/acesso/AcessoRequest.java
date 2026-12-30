package io.github.johnniemattos.petshopcrm.acesso;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados do login e do primeiro acesso.
 *
 * <p>O limite de 30 caracteres respeita o máximo aceito pelo BCrypt (72 bytes).
 */
public record AcessoRequest(

        @NotNull(message = "Informe o funcionário.")
        Long funcionarioId,

        @NotNull(message = "Informe a senha.")
        @Size(min = 4, max = 30, message = "A senha deve ter de 4 a 30 caracteres.")
        String senha
) {

    /** Omite a senha, para que ela não apareça em logs. */
    @Override
    public String toString() {
        return "AcessoRequest[funcionarioId=" + funcionarioId + "]";
    }
}
