package io.github.johnniemattos.petshopcrm.contato;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.RequisicaoInvalidaException;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários de {@link ContatoService}, com os repositórios substituídos por mocks.
 */
@ExtendWith(MockitoExtension.class)
class ContatoServiceTest {

    @Mock
    private ContatoRepository contatoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    private ContatoService contatoService;
    private Cliente cliente;

    @BeforeEach
    void configurar() {
        // Construído manualmente para informar o número de dias da regra (30).
        contatoService = new ContatoService(contatoRepository, clienteRepository, funcionarioRepository, 30);
        cliente = new Cliente("Cliente Teste", "(00) 00000-0001");
        ReflectionTestUtils.setField(cliente, "id", 1L);
    }

    @Test
    void geracaoCriaContatoParaClienteElegivel() {
        when(contatoRepository.findClientesAtivosSemCompraDesde(any())).thenReturn(List.of(cliente));
        when(contatoRepository.existsByClienteIdAndStatus(1L, StatusContato.pendente)).thenReturn(false);
        when(contatoRepository.existsByClienteIdAndDataDoContatoAfter(anyLong(), any())).thenReturn(false);

        GeracaoDeContatosResponse resultado = contatoService.gerarContatosPorInatividade();

        assertThat(resultado.contatosCriados()).isEqualTo(1);
        verify(contatoRepository).save(any(Contato.class));
    }

    @Test
    void geracaoNaoCriaContatoQuandoClienteJaTemPendente() {
        when(contatoRepository.findClientesAtivosSemCompraDesde(any())).thenReturn(List.of(cliente));
        when(contatoRepository.existsByClienteIdAndStatus(1L, StatusContato.pendente)).thenReturn(true);
        when(contatoRepository.existsByClienteIdAndDataDoContatoAfter(anyLong(), any())).thenReturn(false);

        assertThat(contatoService.gerarContatosPorInatividade().contatosCriados()).isZero();
        verify(contatoRepository, never()).save(any());
    }

    @Test
    void geracaoNaoCriaContatoQuandoClienteFoiContatadoRecentemente() {
        when(contatoRepository.findClientesAtivosSemCompraDesde(any())).thenReturn(List.of(cliente));
        when(contatoRepository.existsByClienteIdAndStatus(1L, StatusContato.pendente)).thenReturn(false);
        when(contatoRepository.existsByClienteIdAndDataDoContatoAfter(anyLong(), any())).thenReturn(true);

        assertThat(contatoService.gerarContatosPorInatividade().contatosCriados()).isZero();
        verify(contatoRepository, never()).save(any());
    }

    @Test
    void execucaoDeContatoJaExecutadoLancaConflito() {
        Contato contato = new Contato(cliente, LocalDate.now(), "Motivo");
        contato.registrarExecucao(new Funcionario("Funcionario Teste"), StatusContato.realizado, null);
        when(contatoRepository.findById(5L)).thenReturn(Optional.of(contato));

        assertThatThrownBy(() -> contatoService.registrarExecucao(5L,
                new ExecucaoContatoRequest(1L, StatusContato.nao_atendeu, null)))
                .isInstanceOf(ConflitoException.class);
    }

    @Test
    void execucaoComResultadoPendenteLancaRequisicaoInvalida() {
        when(contatoRepository.findById(5L))
                .thenReturn(Optional.of(new Contato(cliente, LocalDate.now(), "Motivo")));

        assertThatThrownBy(() -> contatoService.registrarExecucao(5L,
                new ExecucaoContatoRequest(1L, StatusContato.pendente, null)))
                .isInstanceOf(RequisicaoInvalidaException.class);
    }

    @Test
    void compraAntigaNaoCancelaContatosDeInatividade() {
        contatoService.cancelarContatosDeInatividade(1L, OffsetDateTime.now().minusDays(60));

        verify(contatoRepository, never()).findByClienteIdAndStatusAndMotivo(anyLong(), any(), any());
    }
}
