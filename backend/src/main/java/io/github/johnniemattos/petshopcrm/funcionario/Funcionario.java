package io.github.johnniemattos.petshopcrm.funcionario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Funcionário do pet shop (ex.: vendedor responsável por uma compra).
 * Mapeia a tabela {@code funcionario}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 2.
 * Funcionários não são excluídos: são desativados, pois compras, contatos
 * e tarefas antigas os referenciam.
 */
@Entity
@Table(name = "funcionario")
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    /** Texto livre (ex.: Atendente, Veterinário, Gerente). */
    @Column(name = "cargo", length = 50)
    private String cargo;

    /** Inicia como true, igual ao DEFAULT da coluna. */
    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    /** Resultado do BCrypt sobre a senha de acesso; null enquanto o funcionário não criar a senha. */
    @Column(name = "senha_hash", length = 100)
    private String senhaHash;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected Funcionario() {
    }

    public Funcionario(String nome) {
        this.nome = nome;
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

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public boolean temSenha() {
        return senhaHash != null;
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
