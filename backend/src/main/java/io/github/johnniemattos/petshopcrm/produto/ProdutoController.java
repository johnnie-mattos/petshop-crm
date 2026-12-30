package io.github.johnniemattos.petshopcrm.produto;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints do catálogo de produtos de referência.
 *
 * <ul>
 *   <li>{@code POST /produtos}: cadastra um produto (201 Created; 409 se o código já existir).</li>
 *   <li>{@code GET /produtos}: lista os produtos, ativos e inativos, em ordem alfabética.</li>
 *   <li>{@code GET /produtos/{id}}: consulta um produto (404 se não existir).</li>
 *   <li>{@code PUT /produtos/{id}}: altera os dados de um produto (409 se o código for de outro).</li>
 *   <li>{@code PATCH /produtos/{id}/situacao}: desativa ou reativa um produto.</li>
 * </ul>
 */
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping
    public ResponseEntity<ProdutoResponse> cadastrar(@RequestBody @Valid ProdutoRequest dados) {
        ProdutoResponse criado = produtoService.cadastrar(dados);
        URI local = URI.create("/produtos/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return produtoService.listar();
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscarPorId(@PathVariable Long id) {
        return produtoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ProdutoRequest dados) {
        return produtoService.atualizar(id, dados);
    }

    @PatchMapping("/{id}/situacao")
    public ProdutoResponse alterarSituacao(@PathVariable Long id, @RequestBody @Valid SituacaoProdutoRequest dados) {
        return produtoService.alterarSituacao(id, dados.ativo());
    }
}
