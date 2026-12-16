package io.github.johnniemattos.petshopcrm.pet;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de pets.
 *
 * <ul>
 *   <li>{@code POST /clientes/{clienteId}/pets}: cadastra um pet para o cliente (201 Created).</li>
 *   <li>{@code GET /clientes/{clienteId}/pets}: lista os pets do cliente.</li>
 *   <li>{@code GET /pets/{id}}: consulta um pet.</li>
 * </ul>
 */
@RestController
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping("/clientes/{clienteId}/pets")
    public ResponseEntity<PetResponse> cadastrar(@PathVariable Long clienteId,
                                                 @RequestBody @Valid PetRequest dados) {
        PetResponse criado = petService.cadastrar(clienteId, dados);
        URI local = URI.create("/pets/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping("/clientes/{clienteId}/pets")
    public List<PetResponse> listarPorCliente(@PathVariable Long clienteId) {
        return petService.listarPorCliente(clienteId);
    }

    @GetMapping("/pets/{id}")
    public PetResponse buscarPorId(@PathVariable Long id) {
        return petService.buscarPorId(id);
    }
}
