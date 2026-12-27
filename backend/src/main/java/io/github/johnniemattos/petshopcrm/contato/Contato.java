package io.github.johnniemattos.petshopcrm.contato;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Lembrete ou oportunidade de contato com um cliente. Mapeia a tabela {@code contato}.
 *
 * <p>Definição da tabela: docs/dicionario-de-dados.md, seção 9.
 * Criado automaticamente pelas regras do sistema (sem funcionário) ou manualmente.
 * Ao ser executado, recebe o funcionário, o resultado e o instante da execução.
 */
@Entity
@Table(name = "contato")
public class Contato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    /** Quem realizou o contato; nulo enquanto pendente. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    /** Dia em que o contato deve ser feito. */
    @Column(name = "data_do_contato", nullable = false)
    private LocalDate dataDoContato;

    /** Instante da execução; nulo enquanto pendente. */
    @Column(name = "realizado_em")
    private OffsetDateTime realizadoEm;

    @Column(name = "motivo", length = 200)
    private String motivo;

    /** Gravado como texto (o nome do enum), conforme a restrição contato_status_check. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusContato status = StatusContato.pendente;

    @Column(name = "observacoes")
    private String observacoes;

    /** Exigido pelo JPA. Não utilizar diretamente. */
    protected Contato() {
    }

    public Contato(Cliente cliente, LocalDate dataDoContato, String motivo) {
        this.cliente = cliente;
        this.dataDoContato = dataDoContato;
        this.motivo = motivo;
    }

    public boolean isPendente() {
        return status == StatusContato.pendente;
    }

    /**
     * Registra a execução do contato por um funcionário.
     *
     * @param resultado realizado, nao_atendeu ou cancelado
     */
    public void registrarExecucao(Funcionario funcionario, StatusContato resultado, String observacoes) {
        this.funcionario = funcionario;
        this.status = resultado;
        this.realizadoEm = OffsetDateTime.now();
        this.observacoes = observacoes;
    }

    /** Cancelamento feito pelo sistema, sem funcionário (ex.: o cliente voltou a comprar). */
    public void cancelarAutomaticamente(String justificativa) {
        this.status = StatusContato.cancelado;
        this.observacoes = justificativa;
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

    public LocalDate getDataDoContato() {
        return dataDoContato;
    }

    public OffsetDateTime getRealizadoEm() {
        return realizadoEm;
    }

    public String getMotivo() {
        return motivo;
    }

    public StatusContato getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
