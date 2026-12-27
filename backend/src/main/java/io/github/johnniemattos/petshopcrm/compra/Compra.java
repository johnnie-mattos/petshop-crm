package io.github.johnniemattos.petshopcrm.compra;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Venda realizada no sistema Open, registrada no CRM por referência.
 * Mapeia a tabela {@code compra}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 7.
 * A compra é dona de seus itens: itens são gravados e excluídos junto com ela.
 */
@Entity
@Table(name = "compra")
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    /** Vendedor responsável. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Funcionario funcionario;

    @Column(name = "data_da_compra", nullable = false)
    private OffsetDateTime dataDaCompra;

    /** Total oficial da venda; pode diferir da soma dos itens. */
    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "forma_de_pagamento", length = 30)
    private String formaDePagamento;

    /** Identificador da venda no Open; único quando informado. */
    @Column(name = "codigo_externo", length = 50, unique = true)
    private String codigoExterno;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    /**
     * Itens da compra. {@code cascade = ALL}: gravar a compra grava os itens.
     * {@code orphanRemoval}: item retirado da lista é excluído do banco.
     */
    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemDaCompra> itens = new ArrayList<>();

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected Compra() {
    }

    public Compra(Cliente cliente, Funcionario funcionario) {
        this.cliente = cliente;
        this.funcionario = funcionario;
    }

    /** Executado pelo JPA imediatamente antes de cada INSERT e UPDATE. */
    @PrePersist
    @PreUpdate
    void registrarAtualizacao() {
        this.atualizadoEm = OffsetDateTime.now();
    }

    /** Acrescenta um item e liga o item a esta compra (os dois lados do relacionamento). */
    public void adicionarItem(ItemDaCompra item) {
        item.definirCompra(this);
        this.itens.add(item);
    }

    /** Soma dos subtotais dos itens, arredondada a 2 casas decimais. */
    public BigDecimal somaDosItens() {
        return itens.stream()
                .map(ItemDaCompra::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public OffsetDateTime getDataDaCompra() {
        return dataDaCompra;
    }

    public void setDataDaCompra(OffsetDateTime dataDaCompra) {
        this.dataDaCompra = dataDaCompra;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getFormaDePagamento() {
        return formaDePagamento;
    }

    public void setFormaDePagamento(String formaDePagamento) {
        this.formaDePagamento = formaDePagamento;
    }

    public String getCodigoExterno() {
        return codigoExterno;
    }

    public void setCodigoExterno(String codigoExterno) {
        this.codigoExterno = codigoExterno;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    /** Lista somente leitura: itens são acrescentados por {@link #adicionarItem}. */
    public List<ItemDaCompra> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
