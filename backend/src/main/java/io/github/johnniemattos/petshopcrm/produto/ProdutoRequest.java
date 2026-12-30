package io.github.johnniemattos.petshopcrm.produto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados recebidos pela API para cadastrar ou alterar um produto de referência
 * (docs/dicionario-de-dados.md, seção 4).
 */
public record ProdutoRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 200, message = "O nome deve ter no máximo 200 caracteres.")
        String nome,

        @NotBlank(message = "O código é obrigatório.")
        @Size(max = 50, message = "O código deve ter no máximo 50 caracteres.")
        String codigo,

        @Size(max = 80, message = "A categoria deve ter no máximo 80 caracteres.")
        String categoria,

        @Size(max = 80, message = "A marca deve ter no máximo 80 caracteres.")
        String marca,

        @PositiveOrZero(message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter no máximo 8 dígitos inteiros e 2 decimais.")
        BigDecimal preco
) {
}
