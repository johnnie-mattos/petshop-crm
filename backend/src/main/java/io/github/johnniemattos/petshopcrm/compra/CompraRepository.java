package io.github.johnniemattos.petshopcrm.compra;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Acesso à tabela {@code compra}. Os itens são gravados em cascata com a compra.
 */
public interface CompraRepository extends JpaRepository<Compra, Long> {

    /** Histórico do cliente, da compra mais recente para a mais antiga. */
    List<Compra> findByClienteIdOrderByDataDaCompraDesc(Long clienteId);

    /** Indica se já existe compra com o código da venda no Open. */
    boolean existsByCodigoExterno(String codigoExterno);

    /**
     * Produtos mais comprados pelo cliente: ordenados pelo número de compras em que aparecem
     * e, em caso de empate, pela compra mais recente. {@code pagina} limita a quantidade.
     */
    @Query("""
            SELECT new io.github.johnniemattos.petshopcrm.compra.ProdutoFrequenteResponse(
                       p.id, p.nome, COUNT(DISTINCT c.id), MAX(c.dataDaCompra))
            FROM ItemDaCompra i
                JOIN i.compra c
                JOIN i.produto p
            WHERE c.cliente.id = :clienteId
            GROUP BY p.id, p.nome
            ORDER BY COUNT(DISTINCT c.id) DESC, MAX(c.dataDaCompra) DESC
            """)
    List<ProdutoFrequenteResponse> buscarProdutosFrequentes(@Param("clienteId") Long clienteId, Pageable pagina);
}
