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
        produto.setCategoria(dados.categoria());
        produto.setMarca(dados.marca());
        produto.setPreco(dados.preco());

        ProdutoReferencia salvo = produtoRepository.save(produto);
        return ProdutoResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAll().stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .map(ProdutoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado."));
    }
}
