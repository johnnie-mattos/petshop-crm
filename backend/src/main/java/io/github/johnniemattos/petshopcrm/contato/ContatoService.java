package io.github.johnniemattos.petshopcrm.contato;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import io.github.johnniemattos.petshopcrm.erro.RequisicaoInvalidaException;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Regras de negócio dos contatos com clientes.
 *
 * <p>Geração automática ("cliente sem comprar há N dias", N configurável em
 * {@code petshop.contatos.dias-sem-compra}, padrão 30):
 * <ul>
 *   <li>considera apenas clientes ativos;</li>
 *   <li>cliente sem compras é avaliado pela data de cadastro;</li>
 *   <li>não gera contato se o cliente tiver contato pendente ou qualquer contato nos últimos N dias.</li>
 * </ul>
 * Ao registrar uma compra recente, os contatos pendentes de inatividade do cliente são cancelados.
 */
@Service
public class ContatoService {

    /** Motivo gravado nos contatos gerados pela regra de inatividade. */
    public static final String MOTIVO_INATIVIDADE = "Cliente sem compras recentes";

    private final ContatoRepository contatoRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final int diasSemCompra;

    public ContatoService(ContatoRepository contatoRepository,
                          ClienteRepository clienteRepository,
                          FuncionarioRepository funcionarioRepository,
                          @Value("${petshop.contatos.dias-sem-compra:30}") int diasSemCompra) {
        this.contatoRepository = contatoRepository;
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.diasSemCompra = diasSemCompra;
    }

    /** Cria contatos pendentes, para hoje, para os clientes elegíveis à regra de inatividade. */
    @Transactional
    public GeracaoDeContatosResponse gerarContatosPorInatividade() {
        LocalDate hoje = LocalDate.now();
        OffsetDateTime limite = OffsetDateTime.now().minusDays(diasSemCompra);

        int criados = 0;
        for (Cliente cliente : contatoRepository.findClientesAtivosSemCompraDesde(limite)) {
            boolean temPendente = contatoRepository.existsByClienteIdAndStatus(
                    cliente.getId(), StatusContato.pendente);
            boolean contatadoRecentemente = contatoRepository.existsByClienteIdAndDataDoContatoAfter(
                    cliente.getId(), hoje.minusDays(diasSemCompra));

            if (!temPendente && !contatadoRecentemente) {
                contatoRepository.save(new Contato(cliente, hoje, MOTIVO_INATIVIDADE));
                criados++;
            }
        }
        return new GeracaoDeContatosResponse(criados);
    }

    /** Contatos pendentes de hoje e dos dias anteriores, os mais antigos primeiro. */
    @Transactional(readOnly = true)
    public List<ContatoResponse> contatosDoDia() {
        return contatoRepository
                .findByStatusAndDataDoContatoLessThanEqualOrderByDataDoContatoAscIdAsc(
                        StatusContato.pendente, LocalDate.now())
                .stream()
                .map(ContatoResponse::de)
                .toList();
    }

    /** Todos os contatos do cliente (qualquer situação), do mais recente para o mais antigo. */
    @Transactional(readOnly = true)
    public List<ContatoResponse> contatosDoCliente(Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente " + clienteId + " não encontrado.");
        }
        return contatoRepository.findByClienteIdOrderByDataDoContatoDescIdDesc(clienteId).stream()
                .map(ContatoResponse::de)
                .toList();
    }

    @Transactional
    public ContatoResponse registrarExecucao(Long contatoId, ExecucaoContatoRequest dados) {
        Contato contato = contatoRepository.findById(contatoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contato " + contatoId + " não encontrado."));

        if (!contato.isPendente()) {
            throw new ConflitoException("O contato " + contatoId + " já foi executado (situação: "
                    + contato.getStatus() + ").");
        }
        if (dados.resultado() == StatusContato.pendente) {
            throw new RequisicaoInvalidaException(
                    "O resultado deve ser realizado, nao_atendeu ou cancelado.");
        }

        Funcionario funcionario = funcionarioRepository.findById(dados.funcionarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Funcionário " + dados.funcionarioId() + " não encontrado."));

        contato.registrarExecucao(funcionario, dados.resultado(), dados.observacoes());
        return ContatoResponse.de(contato);
    }

    @Transactional
    public ContatoResponse agendarManualmente(Long clienteId, ContatoManualRequest dados) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + clienteId + " não encontrado."));

        LocalDate data = dados.dataDoContato() != null ? dados.dataDoContato() : LocalDate.now();
        Contato contato = new Contato(cliente, data, dados.motivo());
        contato.setObservacoes(dados.observacoes());

        return ContatoResponse.de(contatoRepository.save(contato));
    }

    /**
     * Cancela os contatos pendentes de inatividade do cliente quando é registrada uma compra
     * recente (dentro do período da regra). Compras antigas, registradas depois, não cancelam.
     */
    @Transactional
    public void cancelarContatosDeInatividade(Long clienteId, OffsetDateTime dataDaCompra) {
        if (dataDaCompra.isBefore(OffsetDateTime.now().minusDays(diasSemCompra))) {
            return;
        }
        contatoRepository
                .findByClienteIdAndStatusAndMotivo(clienteId, StatusContato.pendente, MOTIVO_INATIVIDADE)
                .forEach(contato -> contato.cancelarAutomaticamente(
                        "Cancelado automaticamente: o cliente voltou a comprar."));
    }
}
