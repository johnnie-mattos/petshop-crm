package io.github.johnniemattos.petshopcrm.compra;

import java.math.BigDecimal;

/**
 * Item de uma compra devolvido pela API.
 */
public record ItemDaCompraResponse(
        Long id,
        Long produtoId,
        String produtoNome,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal desconto,
        BigDecimal subtotal
) {

    public static ItemDaCompraResponse de(ItemDaCompra item) {
        return new ItemDaCompraResponse(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getDesconto(),
                item.subtotal()
        );
    }
}
