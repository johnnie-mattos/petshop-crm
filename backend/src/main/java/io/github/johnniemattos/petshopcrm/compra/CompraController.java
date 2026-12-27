package io.github.johnniemattos.petshopcrm.compra;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de compras.
 *
 * <ul>
 *   <li>{@code POST /compras}: registra uma compra com seus itens (201 Created).</li>
 *   <li>{@code GET /compras/{id}}: consulta uma compra com seus itens.</li>
 *   <li>{@code GET /clientes/{clienteId}/compras}: histórico de compras do cliente.</li>
 *   <li>{@code GET /clientes/{clienteId}/produtos-frequentes}: produtos que o cliente costuma levar.</li>
 * </ul>
 */
@RestController
public class CompraController {

    private final CompraService compraService;

    public CompraController(CompraService compraService) {
        this.compraService = compraService;
    }

    @PostMapping("/compras")
    public ResponseEntity<CompraResponse> registrar(@RequestBody @Valid CompraRequest dados) {
        CompraResponse criada = compraService.registrar(dados);
        URI local = URI.create("/compras/" + criada.id());
        return ResponseEntity.created(local).body(criada);
    }

    @GetMapping("/compras/{id}")
    public CompraResponse buscarPorId(@PathVariable Long id) {
        return compraService.buscarPorId(id);
    }

    @GetMapping("/clientes/{clienteId}/compras")
    public List<CompraResponse> historicoDoCliente(@PathVariable Long clienteId) {
        return compraService.historicoDoCliente(clienteId);
    }

    @GetMapping("/clientes/{clienteId}/produtos-frequentes")
    public List<ProdutoFrequenteResponse> produtosFrequentes(@PathVariable Long clienteId,
                                                             @RequestParam(defaultValue = "3") int limite) {
        return compraService.produtosFrequentes(clienteId, limite);
    }
}
