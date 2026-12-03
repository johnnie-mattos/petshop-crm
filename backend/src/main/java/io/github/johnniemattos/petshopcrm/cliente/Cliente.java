package io.github.johnniemattos.petshopcrm.cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.OffsetDateTime;

/**
 * Cliente do pet shop. Mapeia a tabela {@code cliente}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 1.
 * Clientes não são excluídos: são desativados ({@code ativo = false}),
 * preservando o histórico de compras, contatos e tarefas.
 */
@Entity
@Table(name = "cliente")
public class Cliente {

    /** Chave primária, gerada pelo banco (BIGSERIAL). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    /** Texto, para preservar +55, DDD e formatação. */
    @Column(name = "telefone", nullable = false, length = 20)
    private String telefone;

    /** Opcional e único; apenas dígitos (11). */
    @Column(name = "cpf", length = 11, unique = true)
    private String cpf;

    @Column(name = "endereco")
    private String endereco;

    @Column(name = "observacoes")
    private String observacoes;

    /**
     * Preenchida pelo banco no INSERT (DEFAULT CURRENT_TIMESTAMP).
     * Não é enviada pela aplicação; o Hibernate lê o valor gerado após a gravação.
     */
    @Generated(event = EventType.INSERT)
    @Column(name = "data_de_cadastro", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime dataDeCadastro;

    /** Inicia como true, igual ao DEFAULT da coluna. */
    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected Cliente() {
    }

    public Cliente(String nome, String telefone) {
        this.nome = nome;
        this.telefone = telefone;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public OffsetDateTime getDataDeCadastro() {
        return dataDeCadastro;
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
}
