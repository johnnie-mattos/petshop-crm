package io.github.johnniemattos.petshopcrm.produto;

import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio do catálogo de produtos de referência.
 */
@Service
public class ProdutoService {

    private final ProdutoReferenciaRepository produtoRepository;

    public ProdutoService(ProdutoReferenciaRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public ProdutoResponse cadastrar(ProdutoRequest dados) {
        if (produtoRepository.existsByCodigo(dados.codigo())) {
            throw new ConflitoException("Já existe um produto cadastrado com o código " + dados.codigo() + ".");
        }

        ProdutoReferencia produto = new ProdutoReferencia(dados.nome(), dados.codigo());
        preencher(produto, dados);

        ProdutoReferencia salvo = produtoRepository.save(produto);
        return ProdutoResponse.de(salvo);
    }

    /** Lista os produtos, ativos e inativos, em ordem alfabética. */
    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAllByOrderByNomeAsc().stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.de(encontrar(id));
    }

    /**
     * Altera os dados do produto, inclusive o código. As compras registradas não são
     * afetadas: referenciam o {@code id} do produto e guardam o preço praticado.
     */
    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest dados) {
        ProdutoReferencia produto = encontrar(id);
        if (produtoRepository.existsByCodigoAndIdNot(dados.codigo(), id)) {
            throw new ConflitoException("Já existe outro produto cadastrado com o código " + dados.codigo() + ".");
        }
        produto.setNome(dados.nome());
        produto.setCodigo(dados.codigo());
        preencher(produto, dados);
        return gravar(produto);
    }

    /** Desativa ({@code ativo = false}) ou reativa ({@code ativo = true}) o produto. */
    @Transactional
    public ProdutoResponse alterarSituacao(Long id, boolean ativo) {
        ProdutoReferencia produto = encontrar(id);
        if (ativo) {
            produto.reativar();
        } else {
            produto.desativar();
        }
        return gravar(produto);
    }

    private ProdutoReferencia encontrar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado."));
    }

    private void preencher(ProdutoReferencia produto, ProdutoRequest dados) {
        produto.setCategoria(dados.categoria());
        produto.setMarca(dados.marca());
        produto.setPreco(dados.preco());
    }

    /** Envia a alteração ao banco antes de montar a resposta, para que ela contenha o novo {@code atualizadoEm}. */
    private ProdutoResponse gravar(ProdutoReferencia produto) {
        return ProdutoResponse.de(produtoRepository.saveAndFlush(produto));
    }
}
