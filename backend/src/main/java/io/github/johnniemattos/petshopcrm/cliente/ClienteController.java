package io.github.johnniemattos.petshopcrm.cliente;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de clientes.
 *
 * <ul>
 *   <li>{@code POST /clientes}: cadastra um cliente (201 Created).</li>
 *   <li>{@code GET /clientes}: lista os clientes.</li>
 *   <li>{@code GET /clientes/{id}}: consulta um cliente (404 se não existir).</li>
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
    public List<ClienteResponse> listar() {
        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }
}