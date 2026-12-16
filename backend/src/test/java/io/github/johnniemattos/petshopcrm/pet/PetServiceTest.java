package io.github.johnniemattos.petshopcrm.pet;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link PetService}, com repositórios substituídos por mocks.
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    private static final PetRequest PET_VAZIO = new PetRequest(null, null, null, null, null, null);

    @Mock
    private PetRepository petRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private PetService petService;

    @Test
    void cadastrarParaClienteInexistenteLancaNaoEncontradoESemGravar() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.cadastrar(999L, PET_VAZIO))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("999");

        verify(petRepository, never()).save(any());
    }

    /** Decisão de negócio: clientes inativos podem receber cadastro de pet. */
    @Test
    void cadastrarParaClienteInativoGravaNormalmente() {
        Cliente inativo = new Cliente("Cliente Teste", "(00) 00000-0001");
        inativo.desativar();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(inativo));
        when(petRepository.save(any(Pet.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PetRequest dados = new PetRequest("Pet Teste", "gato", null, null, null, null);
        PetResponse resposta = petService.cadastrar(1L, dados);

        assertThat(resposta.nome()).isEqualTo("Pet Teste");
        assertThat(resposta.ativo()).isTrue();
    }

    @Test
    void listarPetsDeClienteInexistenteLancaNaoEncontrado() {
        when(clienteRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> petService.listarPorCliente(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void buscarPetInexistenteLancaNaoEncontrado() {
        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Pet 999");
    }
}
