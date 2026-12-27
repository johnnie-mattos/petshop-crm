package io.github.johnniemattos.petshopcrm.compra;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Dados recebidos pela API para registrar uma compra com seus itens
 * (docs/dicionario-de-dados.md, seções 7 e 8).
 *
 * <ul>
 *   <li>{@code dataDaCompra}: opcional; quando ausente, o instante do registro.
 *       Formato: 2026-12-20T10:30:00-03:00.</li>
 *   <li>{@code valorTotal}: opcional; quando ausente, a soma dos subtotais dos itens.</li>
 *   <li>{@code itens}: ao menos um item.</li>
 * </ul>
 */
public record CompraRequest(

        @NotNull(message = "O cliente é obrigatório.")
        Long clienteId,

        @NotNull(message = "O vendedor é obrigatório.")
        Long funcionarioId,

        @PastOrPresent(message = "A data da compra não pode estar no futuro.")
        OffsetDateTime dataDaCompra,

        @PositiveOrZero(message = "O valor total não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O valor total deve ter no máximo 8 dígitos inteiros e 2 decimais.")
        BigDecimal valorTotal,

        @Size(max = 30, message = "A forma de pagamento deve ter no máximo 30 caracteres.")
        String formaDePagamento,

        @Size(max = 50, message = "O código externo deve ter no máximo 50 caracteres.")
        String codigoExterno,

        @NotEmpty(message = "A compra deve ter ao menos um item.")
        List<@Valid ItemDaCompraRequest> itens
) {
}
