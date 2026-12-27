package io.github.johnniemattos.petshopcrm.compra;

import io.github.johnniemattos.petshopcrm.produto.ProdutoReferencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Linha de produto de uma compra. Mapeia a tabela {@code item_da_compra}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 8.
 * O subtotal não é armazenado: é calculado como quantidade × valor unitário − desconto.
 */
@Entity
@Table(name = "item_da_compra")
public class ItemDaCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_referencia_id", nullable = false)
    private ProdutoReferencia produto;

    /** Aceita fração (ex.: 1,500 kg). */
    @Column(name = "quantidade", nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    /** Valor praticado por unidade na venda, antes do desconto do item. */
    @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    /** Valor total do desconto do item, em reais. */
    @Column(name = "desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal desconto = BigDecimal.ZERO;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected ItemDaCompra() {
    }

    public ItemDaCompra(ProdutoReferencia produto, BigDecimal quantidade,
                        BigDecimal valorUnitario, BigDecimal desconto) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.desconto = desconto;
    }

    /** Usado por {@link Compra#adicionarItem}; não chamar diretamente. */
    void definirCompra(Compra compra) {
        this.compra = compra;
    }

    /** Quantidade × valor unitário, antes do desconto. */
    public BigDecimal valorBruto() {
        return quantidade.multiply(valorUnitario);
    }

    /** Valor bruto − desconto, arredondado a 2 casas decimais. */
    public BigDecimal subtotal() {
        return valorBruto().subtract(desconto).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Compra getCompra() {
        return compra;
    }

    public ProdutoReferencia getProduto() {
        return produto;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }
}
