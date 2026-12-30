package io.github.johnniemattos.petshopcrm.produto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela {@code produto_referencia}.
 */
public interface ProdutoReferenciaRepository extends JpaRepository<ProdutoReferencia, Long> {

    /** Indica se existe produto com o código informado (código do Open). */
    boolean existsByCodigo(String codigo);

    /** Indica se o código informado pertence a outro produto, diferente do de identificador {@code id}. */
    boolean existsByCodigoAndIdNot(String codigo, Long id);

    /** Todos os produtos, ativos e inativos, em ordem alfabética. */
    List<ProdutoReferencia> findAllByOrderByNomeAsc();
}
