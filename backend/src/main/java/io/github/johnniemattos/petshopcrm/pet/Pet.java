package io.github.johnniemattos.petshopcrm.pet;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Pet de um cliente. Mapeia a tabela {@code pet}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 3.
 * Relacionamento Cliente 1:N Pet: todo pet pertence a exatamente um cliente.
 * Os dados digitados são opcionais. Pets não são excluídos: são desativados.
 */
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Tutor do pet (chave estrangeira cliente_id). Carregado sob demanda (LAZY). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "nome", length = 100)
    private String nome;

    @Column(name = "especie", length = 50)
    private String especie;

    @Column(name = "raca", length = 80)
    private String raca;

    /** Valores esperados: pequeno, médio, grande. Texto livre, conforme o dicionário. */
    @Column(name = "porte", length = 20)
    private String porte;

    /** Pode ser aproximada; a observação fica em {@code observacoes}. */
    @Column(name = "data_de_nascimento")
    private LocalDate dataDeNascimento;

    @Column(name = "observacoes")
    private String observacoes;

    /** Inicia como true, igual ao DEFAULT da coluna. */
    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected Pet() {
    }

    public Pet(Cliente cliente) {
        this.cliente = cliente;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public String getPorte() {
        return porte;
    }

    public void setPorte(String porte) {
        this.porte = porte;
    }

    public LocalDate getDataDeNascimento() {
        return dataDeNascimento;
    }

    public void setDataDeNascimento(LocalDate dataDeNascimento) {
        this.dataDeNascimento = dataDeNascimento;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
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
