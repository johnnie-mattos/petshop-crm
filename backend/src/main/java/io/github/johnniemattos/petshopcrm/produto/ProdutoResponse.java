package io.github.johnniemattos.petshopcrm.produto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Dados de um produto de referência devolvidos pela API.
 */
public record ProdutoResponse(
        Long id,
        String nome,
        String codigo,
        String categoria,
        String marca,
        BigDecimal preco,
        boolean ativo,
        OffsetDateTime atualizadoEm
) {

    public static ProdutoResponse de(ProdutoReferencia produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getCodigo(),
                produto.getCategoria(),
                produto.getMarca(),
                produto.getPreco(),
                produto.isAtivo(),
                produto.getAtualizadoEm()
        );
    }
}
