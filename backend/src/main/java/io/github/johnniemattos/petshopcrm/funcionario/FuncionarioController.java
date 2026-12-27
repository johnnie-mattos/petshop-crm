package io.github.johnniemattos.petshopcrm.funcionario;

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
 * Endpoints de funcionários.
 *
 * <ul>
 *   <li>{@code POST /funcionarios}: cadastra um funcionário (201 Created).</li>
 *   <li>{@code GET /funcionarios}: lista os funcionários.</li>
 *   <li>{@code GET /funcionarios/{id}}: consulta um funcionário (404 se não existir).</li>
 * </ul>
 */
@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @PostMapping
    public ResponseEntity<FuncionarioResponse> cadastrar(@RequestBody @Valid FuncionarioRequest dados) {
        FuncionarioResponse criado = funcionarioService.cadastrar(dados);
        URI local = URI.create("/funcionarios/" + criado.id());
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    public List<FuncionarioResponse> listar() {
        return funcionarioService.listar();
    }

    @GetMapping("/{id}")
    public FuncionarioResponse buscarPorId(@PathVariable Long id) {
        return funcionarioService.buscarPorId(id);
    }
}
