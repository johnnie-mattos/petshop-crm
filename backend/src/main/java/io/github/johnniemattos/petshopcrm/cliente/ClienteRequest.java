package io.github.johnniemattos.petshopcrm.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos pela API para cadastrar ou alterar um cliente.
 *
 * <p>As regras espelham docs/dicionario-de-dados.md, seção 1. A validação ocorre
 * antes do acesso ao banco e devolve mensagens legíveis ao usuário.
 */
public record ClienteRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "O telefone é obrigatório.")
        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter exatamente 11 dígitos, sem pontos ou traço.")
        String cpf,

        String endereco,

        String observacoes
) {
}
