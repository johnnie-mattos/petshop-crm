package io.github.johnniemattos.petshopcrm.funcionario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos pela API para cadastrar um funcionário
 * (docs/dicionario-de-dados.md, seção 2).
 */
public record FuncionarioRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @Size(max = 50, message = "O cargo deve ter no máximo 50 caracteres.")
        String cargo
) {
}
