package io.github.johnniemattos.petshopcrm.cliente;

import java.time.OffsetDateTime;

/**
 * Linha da lista de clientes: dados principais e data da última compra
 * ({@code null} se o cliente não tiver compras).
 */
public record ClienteResumoResponse(
        Long id,
        String nome,
        String telefone,
        String cpf,
        boolean ativo,
        OffsetDateTime ultimaCompra
) {
}
