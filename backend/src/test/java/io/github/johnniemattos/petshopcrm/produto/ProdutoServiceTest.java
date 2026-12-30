package io.github.johnniemattos.petshopcrm.produto;

import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link ProdutoService}, com o repositório substituído por mock.
 */
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoReferenciaRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void cadastrarComCodigoJaExistenteLancaConflitoESemGravar() {
        ProdutoRequest dados = new ProdutoRequest(
                "Produto Teste", "TST-0001", null, null, new BigDecimal("10.00"));
        when(produtoRepository.existsByCodigo("TST-0001")).thenReturn(true);

        assertThatThrownBy(() -> produtoService.cadastrar(dados))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("TST-0001");

        verify(produtoRepository, never()).save(any());
    }

    @Test
    void buscarProdutoInexistenteLancaNaoEncontrado() {
        when(produtoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void atualizarComCodigoDeOutroProdutoLancaConflitoESemAlterar() {
        ProdutoReferencia produto = new ProdutoReferencia("Produto Teste", "TST-0001");
        ProdutoRequest dados = new ProdutoRequest("Produto Alterado", "TST-0002", null, null, null);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.existsByCodigoAndIdNot("TST-0002", 1L)).thenReturn(true);

        assertThatThrownBy(() -> produtoService.atualizar(1L, dados))
                .isInstanceOf(ConflitoException.class)
                .hasMessageContaining("TST-0002");

        assertThat(produto.getNome()).isEqualTo("Produto Teste");
        assertThat(produto.getCodigo()).isEqualTo("TST-0001");
        verify(produtoRepository, never()).saveAndFlush(any());
    }

    @Test
    void atualizarProdutoInexistenteLancaNaoEncontrado() {
        ProdutoRequest dados = new ProdutoRequest("Produto Teste", "TST-0001", null, null, null);
        when(produtoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produtoService.atualizar(999L, dados))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
