package io.github.johnniemattos.petshopcrm.produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Produto do catálogo de referência. Mapeia a tabela {@code produto_referencia}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 4.
 * O sistema Open é a fonte oficial de preço e estoque; esta entidade mantém uma
 * cópia de referência. O {@code codigo} é o código do produto no Open.
 * Produtos não são excluídos: são desativados.
 */
@Entity
@Table(name = "produto_referencia")
public class ProdutoReferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 200)
    private String nome;

    @Column(name = "categoria", length = 80)
    private String categoria;

    @Column(name = "marca", length = 80)
    private String marca;

    /** Valor exato (NUMERIC(10,2)); opcional. */
    @Column(name = "preco", precision = 10, scale = 2)
    private BigDecimal preco;

    /** Código do produto no Open. Obrigatório e único. */
    @Column(name = "codigo", nullable = false, length = 50, unique = true)
    private String codigo;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    /** Instante da última gravação, preenchido pela aplicação a cada INSERT e UPDATE. */
    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected ProdutoReferencia() {
    }

    public ProdutoReferencia(String nome, String codigo) {
        this.nome = nome;
        this.codigo = codigo;
    }

    /** Executado pelo JPA imediatamente antes de cada INSERT e UPDATE. */
    @PrePersist
    @PreUpdate
    void registrarAtualizacao() {
        this.atualizadoEm = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
