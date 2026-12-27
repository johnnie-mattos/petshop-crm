package io.github.johnniemattos.petshopcrm.compra;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Item de uma compra recebido pela API (docs/dicionario-de-dados.md, seção 8).
 *
 * <p>{@code valorUnitario} é opcional: quando ausente, utiliza-se o preço de referência
 * do produto. {@code desconto} é opcional e, quando ausente, vale zero.
 */
public record ItemDaCompraRequest(

        @NotNull(message = "O produto é obrigatório.")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        @Digits(integer = 7, fraction = 3, message = "A quantidade deve ter no máximo 7 dígitos inteiros e 3 decimais.")
        BigDecimal quantidade,

        @PositiveOrZero(message = "O valor unitário não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O valor unitário deve ter no máximo 8 dígitos inteiros e 2 decimais.")
        BigDecimal valorUnitario,

        @PositiveOrZero(message = "O desconto não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O desconto deve ter no máximo 8 dígitos inteiros e 2 decimais.")
        BigDecimal desconto
) {
}
