package io.github.johnniemattos.petshopcrm.funcionario;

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
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link FuncionarioService}, com o repositório substituído por mock.
 */
@ExtendWith(MockitoExtension.class)
class FuncionarioServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @InjectMocks
    private FuncionarioService funcionarioService;

    @Test
    void cadastrarSemCargoGravaFuncionarioAtivo() {
        when(funcionarioRepository.save(any(Funcionario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        FuncionarioResponse resposta = funcionarioService.cadastrar(
                new FuncionarioRequest("Funcionário Teste", null));

        assertThat(resposta.nome()).isEqualTo("Funcionário Teste");
        assertThat(resposta.cargo()).isNull();
        assertThat(resposta.ativo()).isTrue();
    }

    @Test
    void buscarFuncionarioInexistenteLancaNaoEncontrado() {
        when(funcionarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> funcionarioService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("999");
    }
}
