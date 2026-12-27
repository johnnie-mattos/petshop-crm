package io.github.johnniemattos.petshopcrm.compra;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.contato.ContatoService;
import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import io.github.johnniemattos.petshopcrm.erro.RequisicaoInvalidaException;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import io.github.johnniemattos.petshopcrm.produto.ProdutoReferencia;
import io.github.johnniemattos.petshopcrm.produto.ProdutoReferenciaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Regras de negócio do registro de compras.
 *
 * <ul>
 *   <li>A compra e seus itens são gravados na mesma transação: qualquer erro desfaz tudo.</li>
 *   <li>Toda compra tem ao menos um item (validado em {@link CompraRequest}).</li>
 *   <li>O desconto de um item não excede o valor bruto do item.</li>
 *   <li>Valor unitário ausente: preço de referência do produto.</li>
 *   <li>Valor total ausente: soma dos subtotais dos itens.</li>
 *   <li>Vendedor e produtos inativos são aceitos (registro de vendas antigas).</li>
 *   <li>Compra recente cancela os contatos pendentes de inatividade do cliente.</li>
 * </ul>
 */
@Service
public class CompraService {

    private final CompraRepository compraRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ProdutoReferenciaRepository produtoRepository;
    private final ContatoService contatoService;

    public CompraService(CompraRepository compraRepository,
                         ClienteRepository clienteRepository,
                         FuncionarioRepository funcionarioRepository,
                         ProdutoReferenciaRepository produtoRepository,
                         ContatoService contatoService) {
        this.compraRepository = compraRepository;
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.produtoRepository = produtoRepository;
        this.contatoService = contatoService;
    }

    @Transactional
    public CompraResponse registrar(CompraRequest dados) {
        if (dados.codigoExterno() != null && compraRepository.existsByCodigoExterno(dados.codigoExterno())) {
            throw new ConflitoException(
                    "Já existe uma compra registrada com o código externo " + dados.codigoExterno() + ".");
        }

        Cliente cliente = clienteRepository.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente " + dados.clienteId() + " não encontrado."));
        Funcionario funcionario = funcionarioRepository.findById(dados.funcionarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Funcionário " + dados.funcionarioId() + " não encontrado."));

        Compra compra = new Compra(cliente, funcionario);
        compra.setDataDaCompra(dados.dataDaCompra() != null ? dados.dataDaCompra() : OffsetDateTime.now());
        compra.setFormaDePagamento(dados.formaDePagamento());
        compra.setCodigoExterno(dados.codigoExterno());

        for (int i = 0; i < dados.itens().size(); i++) {
            compra.adicionarItem(montarItem(i + 1, dados.itens().get(i)));
        }

        compra.setValorTotal(dados.valorTotal() != null ? dados.valorTotal() : compra.somaDosItens());

        Compra salva = compraRepository.save(compra);
        contatoService.cancelarContatosDeInatividade(cliente.getId(), salva.getDataDaCompra());
        return CompraResponse.de(salva);
    }

    @Transactional(readOnly = true)
    public CompraResponse buscarPorId(Long id) {
        return compraRepository.findById(id)
                .map(CompraResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Compra " + id + " não encontrada."));
    }

    /** Histórico de compras do cliente, da mais recente para a mais antiga. */
    @Transactional(readOnly = true)
    public List<CompraResponse> historicoDoCliente(Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente " + clienteId + " não encontrado.");
        }
        return compraRepository.findByClienteIdOrderByDataDaCompraDesc(clienteId).stream()
                .map(CompraResponse::de)
                .toList();
    }

    /**
     * Produtos que o cliente costuma levar.
     *
     * @param limite quantidade de produtos (ajustada ao intervalo de 1 a 10)
     */
    @Transactional(readOnly = true)
    public List<ProdutoFrequenteResponse> produtosFrequentes(Long clienteId, int limite) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente " + clienteId + " não encontrado.");
        }
        int limiteAjustado = Math.max(1, Math.min(limite, 10));
        return compraRepository.buscarProdutosFrequentes(clienteId, PageRequest.of(0, limiteAjustado));
    }

    /**
     * Converte um item da requisição em {@link ItemDaCompra}, aplicando as regras de preço e desconto.
     *
     * @param posicao posição do item na lista (a partir de 1), usada nas mensagens de erro
     */
    private ItemDaCompra montarItem(int posicao, ItemDaCompraRequest dados) {
        ProdutoReferencia produto = produtoRepository.findById(dados.produtoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Item " + posicao + ": produto " + dados.produtoId() + " não encontrado."));

        BigDecimal valorUnitario = dados.valorUnitario() != null ? dados.valorUnitario() : produto.getPreco();
        if (valorUnitario == null) {
            throw new RequisicaoInvalidaException("Item " + posicao + ": informe o valor unitário, pois o produto "
                    + produto.getCodigo() + " não tem preço de referência.");
        }

        BigDecimal desconto = dados.desconto() != null ? dados.desconto() : BigDecimal.ZERO;
        ItemDaCompra item = new ItemDaCompra(produto, dados.quantidade(), valorUnitario, desconto);

        if (desconto.compareTo(item.valorBruto()) > 0) {
            throw new RequisicaoInvalidaException(
                    "Item " + posicao + ": o desconto não pode ser maior que o valor bruto do item.");
        }
        return item;
    }
}
