package io.github.johnniemattos.petshopcrm.produto;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela {@code produto_referencia}.
 */
public interface ProdutoReferenciaRepository extends JpaRepository<ProdutoReferencia, Long> {

    /** Indica se existe produto com o código informado (código do Open). */
    boolean existsByCodigo(String codigo);
}
