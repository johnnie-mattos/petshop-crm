package io.github.johnniemattos.petshopcrm.compra;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Compra devolvida pela API, com seus itens.
 */
public record CompraResponse(
        Long id,
        Long clienteId,
        Long funcionarioId,
        OffsetDateTime dataDaCompra,
        BigDecimal valorTotal,
        String formaDePagamento,
        String codigoExterno,
        OffsetDateTime atualizadoEm,
        List<ItemDaCompraResponse> itens
) {

    public static CompraResponse de(Compra compra) {
        return new CompraResponse(
                compra.getId(),
                compra.getCliente().getId(),
                compra.getFuncionario().getId(),
                compra.getDataDaCompra(),
                compra.getValorTotal(),
                compra.getFormaDePagamento(),
                compra.getCodigoExterno(),
                compra.getAtualizadoEm(),
                compra.getItens().stream().map(ItemDaCompraResponse::de).toList()
        );
    }
}
