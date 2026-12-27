package io.github.johnniemattos.petshopcrm.cliente;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de clientes.
 *
 * <ul>
 *   <li>{@code POST /clientes}: cadastra um cliente (201 Created).</li>
 *   <li>{@code GET /clientes?busca=&incluirInativos=false}: lista ou busca clientes.</li>
 *   <li>{@code GET /clientes/{id}}: consulta um cliente (404 se não existir).</li>
 *   <li>{@code PUT /clientes/{id}}: altera os dados de um cliente.</li>
 *   <li>{@code PATCH /clientes/{id}/situacao}: desativa ou reativa um cliente.</li>
 * </ul>
 */
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> cadastrar(@RequestBody @Valid ClienteRequest dados) {
        ClienteResponse criado = clienteService.cadastrar(dados);
        URI local = URI.create("/clientes/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public List<ClienteResumoResponse> buscar(@RequestParam(required = false) String busca,
                                              @RequestParam(defaultValue = "false") boolean incluirInativos) {
        return clienteService.buscar(busca, incluirInativos);
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest dados) {
        return clienteService.atualizar(id, dados);
    }

    @PatchMapping("/{id}/situacao")
    public ClienteResponse alterarSituacao(@PathVariable Long id, @RequestBody @Valid SituacaoClienteRequest dados) {
        return clienteService.alterarSituacao(id, dados.ativo());
    }
}
