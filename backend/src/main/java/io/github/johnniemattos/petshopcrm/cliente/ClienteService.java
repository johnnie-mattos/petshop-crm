package io.github.johnniemattos.petshopcrm.cliente;

import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Regras de negócio do cadastro de clientes.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteResponse cadastrar(ClienteRequest dados) {
        if (dados.cpf() != null && clienteRepository.existsByCpf(dados.cpf())) {
            throw new ConflitoException("Já existe um cliente cadastrado com o CPF informado.");
        }

        Cliente cliente = new Cliente(dados.nome(), dados.telefone());
        preencher(cliente, dados);

        Cliente salvo = clienteRepository.save(cliente);
        return ClienteResponse.de(salvo);
    }

    /**
     * Lista ou busca clientes, em ordem alfabética.
     *
     * @param busca           texto procurado no nome do cliente, no nome dos pets e,
     *                        quando contém apenas números e símbolos, no telefone e no CPF;
     *                        vazio lista todos
     * @param incluirInativos inclui clientes desativados
     */
    @Transactional(readOnly = true)
    public List<ClienteResumoResponse> buscar(String busca, boolean incluirInativos) {
        if (busca == null || busca.isBlank()) {
            return clienteRepository.listarResumos(incluirInativos);
        }
        String termo = busca.trim().toLowerCase(Locale.ROOT);
        boolean contemLetras = termo.matches(".*\\p{L}.*");
        String digitos = contemLetras ? "" : termo.replaceAll("\\D", "");
        return clienteRepository.buscarResumos("%" + termo + "%", digitos, incluirInativos);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.de(encontrar(id));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest dados) {
        Cliente cliente = encontrar(id);
        if (dados.cpf() != null && clienteRepository.existsByCpfAndIdNot(dados.cpf(), id)) {
            throw new ConflitoException("Já existe outro cliente cadastrado com o CPF informado.");
        }
        cliente.setNome(dados.nome());
        cliente.setTelefone(dados.telefone());
        preencher(cliente, dados);
        return ClienteResponse.de(cliente);
    }

    /** Desativa ({@code ativo = false}) ou reativa ({@code ativo = true}) o cliente. */
    @Transactional
    public ClienteResponse alterarSituacao(Long id, boolean ativo) {
        Cliente cliente = encontrar(id);
        if (ativo) {
            cliente.reativar();
        } else {
            cliente.desativar();
        }
        return ClienteResponse.de(cliente);
    }

    private Cliente encontrar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + id + " não encontrado."));
    }

    private void preencher(Cliente cliente, ClienteRequest dados) {
        cliente.setCpf(dados.cpf());
        cliente.setEndereco(dados.endereco());
        cliente.setObservacoes(dados.observacoes());
    }
}
