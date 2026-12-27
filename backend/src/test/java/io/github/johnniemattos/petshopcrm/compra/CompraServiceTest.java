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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link CompraService}, com os repositórios substituídos por mocks.
 */
@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    private CompraRepository compraRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private ProdutoReferenciaRepository produtoRepository;

    @Mock
    private ContatoService contatoService;

    @InjectMocks
    private CompraService compraService;

    private static ProdutoReferencia produto(String codigo, String preco) {
        ProdutoReferencia produto = new ProdutoReferencia("Produto " + codigo, codigo);
        produto.setPreco(preco == null ? null : new BigDecimal(preco));
        return produto;
    }

    private static CompraRequest compra(BigDecimal valorTotal, String codigoExterno, ItemDaCompraRequest... itens) {
        return new CompraRequest(1L, 1L, null, valorTotal, null, codigoExterno, List.of(itens));
    }

    private void prepararClienteEVendedor() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(new Cliente("Cliente Teste", "(00) 00000-0001")));
        when(funcionarioRepository.findById(1L)).thenReturn(Optional.of(new Funcionario("Funcionario Teste")));
    }

    @Test
    void registrarSemValorTotalCalculaSomaDosItensEUsaPrecoDeReferencia() {
        prepararClienteEVendedor();
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto("TST-1", "10.00")));
        when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto("TST-2", "99.00")));
        when(compraRepository.save(any(Compra.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        // Item 1: 2 x 10,00 (preço de referência) - 1,00 = 19,00
        // Item 2: 1,5 x 18,00 (valor informado) = 27,00
        CompraResponse resposta = compraService.registrar(compra(null, null,
                new ItemDaCompraRequest(1L, new BigDecimal("2"), null, new BigDecimal("1.00")),
                new ItemDaCompraRequest(2L, new BigDecimal("1.500"), new BigDecimal("18.00"), null)));

        assertThat(resposta.valorTotal()).isEqualByComparingTo("46.00");
        assertThat(resposta.itens()).hasSize(2);
        assertThat(resposta.itens().get(0).valorUnitario()).isEqualByComparingTo("10.00");
        assertThat(resposta.itens().get(0).subtotal()).isEqualByComparingTo("19.00");
        assertThat(resposta.itens().get(1).desconto()).isEqualByComparingTo("0");
        assertThat(resposta.dataDaCompra()).isNotNull();
    }

    @Test
    void registrarComValorTotalInformadoMantemOValorOficial() {
        prepararClienteEVendedor();
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto("TST-1", "10.00")));
        when(compraRepository.save(any(Compra.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        CompraResponse resposta = compraService.registrar(compra(new BigDecimal("9.50"), null,
                new ItemDaCompraRequest(1L, BigDecimal.ONE, null, null)));

        assertThat(resposta.valorTotal()).isEqualByComparingTo("9.50");
    }

    @Test
    void registrarComDescontoMaiorQueValorBrutoLancaRequisicaoInvalidaESemGravar() {
        prepararClienteEVendedor();
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto("TST-1", "10.00")));

        assertThatThrownBy(() -> compraService.registrar(compra(null, null,
                new ItemDaCompraRequest(1L, BigDecimal.ONE, null, new BigDecimal("10.01")))))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessageContaining("Item 1");

        verify(compraRepository, never()).save(any());
    }

    @Test
    void registrarProdutoSemPrecoESemValorUnitarioLancaRequisicaoInvalida() {
        prepararClienteEVendedor();
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto("TST-1", null)));

        assertThatThrownBy(() -> compraService.registrar(compra(null, null,
                new ItemDaCompraRequest(1L, BigDecimal.ONE, null, null))))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessageContaining("TST-1");

        verify(compraRepository, never()).save(any());
    }

    @Test
    void registrarComCodigoExternoRepetidoLancaConflito() {
        when(compraRepository.existsByCodigoExterno("OPEN-1")).thenReturn(true);

        assertThatThrownBy(() -> compraService.registrar(compra(null, "OPEN-1",
                new ItemDaCompraRequest(1L, BigDecimal.ONE, null, null))))
                .isInstanceOf(ConflitoException.class);

        verify(compraRepository, never()).save(any());
    }

    @Test
    void registrarParaClienteInexistenteLancaNaoEncontrado() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> compraService.registrar(compra(null, null,
                new ItemDaCompraRequest(1L, BigDecimal.ONE, null, null))))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Cliente 1");
    }
}
