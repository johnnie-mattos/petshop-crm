package io.github.johnniemattos.petshopcrm.compra;

import java.time.OffsetDateTime;

/**
 * Produto que um cliente costuma levar.
 *
 * @param vezesComprado número de compras distintas em que o produto aparece
 * @param ultimaCompra  data da compra mais recente que contém o produto
 */
public record ProdutoFrequenteResponse(
        Long produtoId,
        String nome,
        Long vezesComprado,
        OffsetDateTime ultimaCompra
) {
}
