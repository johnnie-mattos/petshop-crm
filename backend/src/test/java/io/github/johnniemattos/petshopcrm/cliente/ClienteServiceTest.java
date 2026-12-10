package io.github.johnniemattos.petshopcrm.cliente;

import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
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
 * Testes unitários de {@link ClienteService}.
 *
 * <p>O repositório é substituído por um mock (Mockito): os testes não acessam o banco
 * e verificam apenas as regras de negócio do serviço.
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void cadastrarComCpfJaExistenteLancaConflitoESemGravar() {
        ClienteRequest dados = new ClienteRequest(
                "Cliente Teste", "(00) 00000-0001", "00000000001", null, null);
        when(clienteRepository.existsByCpf("00000000001")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.cadastrar(dados))
                .isInstanceOf(ConflitoException.class);

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void cadastrarSemCpfGravaSemVerificarDuplicidade() {
        ClienteRequest dados = new ClienteRequest(
                "Cliente Teste", "(00) 00000-0001", null, null, null);
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        ClienteResponse resposta = clienteService.cadastrar(dados);

        assertThat(resposta.nome()).isEqualTo("Cliente Teste");
        assertThat(resposta.telefone()).isEqualTo("(00) 00000-0001");
        assertThat(resposta.ativo()).isTrue();
        verify(clienteRepository, never()).existsByCpf(any());
    }

    @Test
    void buscarPorIdInexistenteLancaNaoEncontrado() {
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("999");
    }
}