package io.github.johnniemattos.petshopcrm.contato;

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
 * Endpoints de contatos.
 *
 * <ul>
 *   <li>{@code GET /contatos/hoje}: contatos pendentes de hoje e dos dias anteriores.</li>
 *   <li>{@code POST /contatos/geracao}: executa a geração automática de contatos.</li>
 *   <li>{@code POST /contatos/{id}/execucao}: registra o resultado de um contato.</li>
 *   <li>{@code POST /clientes/{clienteId}/contatos}: agenda um contato manualmente.</li>
 *   <li>{@code GET /clientes/{clienteId}/contatos}: contatos do cliente, do mais recente para o mais antigo.</li>
 * </ul>
 */
@RestController
public class ContatoController {

    private final ContatoService contatoService;

    public ContatoController(ContatoService contatoService) {
        this.contatoService = contatoService;
    }

    @GetMapping("/contatos/hoje")
    public List<ContatoResponse> contatosDoDia() {
        return contatoService.contatosDoDia();
    }

    @PostMapping("/contatos/geracao")
    public GeracaoDeContatosResponse gerar() {
        return contatoService.gerarContatosPorInatividade();
    }

    @PostMapping("/contatos/{id}/execucao")
    public ContatoResponse registrarExecucao(@PathVariable Long id,
                                             @RequestBody @Valid ExecucaoContatoRequest dados) {
        return contatoService.registrarExecucao(id, dados);
    }

    @PostMapping("/clientes/{clienteId}/contatos")
    public ResponseEntity<ContatoResponse> agendar(@PathVariable Long clienteId,
                                                   @RequestBody @Valid ContatoManualRequest dados) {
        ContatoResponse criado = contatoService.agendarManualmente(clienteId, dados);
        return ResponseEntity.created(URI.create("/contatos/" + criado.id())).body(criado);
    }

    @GetMapping("/clientes/{clienteId}/contatos")
    public List<ContatoResponse> contatosDoCliente(@PathVariable Long clienteId) {
        return contatoService.contatosDoCliente(clienteId);
    }
}
