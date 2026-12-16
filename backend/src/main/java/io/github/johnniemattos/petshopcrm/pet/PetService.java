package io.github.johnniemattos.petshopcrm.pet;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio do cadastro de pets.
 *
 * <p>O cadastro é permitido também para clientes inativos
 * (decisão registrada como pendência no dicionário de dados).
 */
@Service
public class PetService {

    private final PetRepository petRepository;
    private final ClienteRepository clienteRepository;

    public PetService(PetRepository petRepository, ClienteRepository clienteRepository) {
        this.petRepository = petRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public PetResponse cadastrar(Long clienteId, PetRequest dados) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> clienteNaoEncontrado(clienteId));

        Pet pet = new Pet(cliente);
        pet.setNome(dados.nome());
        pet.setEspecie(dados.especie());
        pet.setRaca(dados.raca());
        pet.setPorte(dados.porte());
        pet.setDataDeNascimento(dados.dataDeNascimento());
        pet.setObservacoes(dados.observacoes());

        Pet salvo = petRepository.save(pet);
        return PetResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public List<PetResponse> listarPorCliente(Long clienteId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw clienteNaoEncontrado(clienteId);
        }
        return petRepository.findByClienteIdOrderByIdAsc(clienteId).stream()
                .map(PetResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public PetResponse buscarPorId(Long id) {
        return petRepository.findById(id)
                .map(PetResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pet " + id + " não encontrado."));
    }

    private RecursoNaoEncontradoException clienteNaoEncontrado(Long clienteId) {
        return new RecursoNaoEncontradoException("Cliente " + clienteId + " não encontrado.");
    }
}
