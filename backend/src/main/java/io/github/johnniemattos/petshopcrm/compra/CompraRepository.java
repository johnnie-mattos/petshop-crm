package io.github.johnniemattos.petshopcrm.compra;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela {@code compra}. Os itens são gravados em cascata com a compra.
 */
public interface CompraRepository extends JpaRepository<Compra, Long> {

    /** Histórico do cliente, da compra mais recente para a mais antiga. */
    List<Compra> findByClienteIdOrderByDataDaCompraDesc(Long clienteId);

    /** Indica se já existe compra com o código da venda no Open. */
    boolean existsByCodigoExterno(String codigoExterno);
}
