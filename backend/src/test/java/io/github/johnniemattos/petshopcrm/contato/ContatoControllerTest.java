package io.github.johnniemattos.petshopcrm.contato;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
import io.github.johnniemattos.petshopcrm.compra.Compra;
import io.github.johnniemattos.petshopcrm.compra.CompraRepository;
import io.github.johnniemattos.petshopcrm.compra.ItemDaCompra;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import io.github.johnniemattos.petshopcrm.produto.ProdutoReferencia;
import io.github.johnniemattos.petshopcrm.produto.ProdutoReferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de contatos (banco petshop_crm_test).
 * Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ContatoControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private ProdutoReferenciaRepository produtoRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ContatoRepository contatoRepository;

    private MockMvc mockMvc;
    private Funcionario vendedor;
    private ProdutoReferencia produto;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        vendedor = funcionarioRepository.save(new Funcionario("Funcionario Teste"));
        ProdutoReferencia novo = new ProdutoReferencia("Produto Teste", "TST-9201");
        novo.setPreco(new BigDecimal("10.00"));
        produto = produtoRepository.save(novo);
    }

    /** Cliente cuja única compra ocorreu há o número de dias informado. */
    private Cliente clienteComCompraHa(int dias, String nome) {
        Cliente cliente = clienteRepository.save(new Cliente(nome, "(00) 00000-0001"));
        Compra compra = new Compra(cliente, vendedor);
        compra.setDataDaCompra(OffsetDateTime.now().minusDays(dias));
        compra.adicionarItem(new ItemDaCompra(produto, BigDecimal.ONE, new BigDecimal("10.00"), BigDecimal.ZERO));
        compra.setValorTotal(new BigDecimal("10.00"));
        compraRepository.save(compra);
        return cliente;
    }

    @Test
    void geracaoCriaContatoSomenteParaClienteSemCompraRecente() throws Exception {
        Cliente inativo = clienteComCompraHa(40, "Cliente Sem Compra Recente");
        clienteComCompraHa(5, "Cliente Com Compra Recente");

        mockMvc.perform(post("/contatos/geracao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contatosCriados").value(1));

        mockMvc.perform(get("/contatos/hoje"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clienteId").value(inativo.getId()))
                .andExpect(jsonPath("$[0].clienteNome").value("Cliente Sem Compra Recente"))
                .andExpect(jsonPath("$[0].status").value("pendente"));
    }

    @Test
    void geracaoNaoDuplicaContatoNaSegundaExecucao() throws Exception {
        clienteComCompraHa(40, "Cliente Teste");

        mockMvc.perform(post("/contatos/geracao")).andExpect(jsonPath("$.contatosCriados").value(1));
        mockMvc.perform(post("/contatos/geracao")).andExpect(jsonPath("$.contatosCriados").value(0));
    }

    @Test
    void geracaoIgnoraClienteInativo() throws Exception {
        Cliente cliente = clienteComCompraHa(40, "Cliente Teste");
        cliente.desativar();

        mockMvc.perform(post("/contatos/geracao")).andExpect(jsonPath("$.contatosCriados").value(0));
    }

    @Test
    void execucaoRegistraResultadoEImpedeNovaExecucao() throws Exception {
        Cliente cliente = clienteComCompraHa(40, "Cliente Teste");
        Contato contato = contatoRepository.save(new Contato(cliente, LocalDate.now(), "Motivo"));
        String corpo = """
                {"funcionarioId": %d, "resultado": "realizado", "observacoes": "Cliente vai passar na loja"}
                """.formatted(vendedor.getId());

        mockMvc.perform(post("/contatos/{id}/execucao", contato.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("realizado"))
                .andExpect(jsonPath("$.funcionarioId").value(vendedor.getId()))
                .andExpect(jsonPath("$.realizadoEm").isNotEmpty());

        mockMvc.perform(post("/contatos/{id}/execucao", contato.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void compraRecenteCancelaContatoPendenteDeInatividade() throws Exception {
        Cliente cliente = clienteComCompraHa(40, "Cliente Teste");
        Contato contato = contatoRepository.save(
                new Contato(cliente, LocalDate.now(), ContatoService.MOTIVO_INATIVIDADE));
        String compra = """
                {"clienteId": %d, "funcionarioId": %d, "itens": [{"produtoId": %d, "quantidade": 1}]}
                """.formatted(cliente.getId(), vendedor.getId(), produto.getId());

        mockMvc.perform(post("/compras").contentType(MediaType.APPLICATION_JSON).content(compra))
                .andExpect(status().isCreated());

        assertThat(contatoRepository.findById(contato.getId()).orElseThrow().getStatus())
                .isEqualTo(StatusContato.cancelado);
    }

    @Test
    void agendamentoManualCriaContatoPendente() throws Exception {
        Cliente cliente = clienteComCompraHa(5, "Cliente Teste");

        mockMvc.perform(post("/clientes/{clienteId}/contatos", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivo\": \"Avisar chegada da racao\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("pendente"))
                .andExpect(jsonPath("$.dataDoContato").value(LocalDate.now().toString()));
    }

    @Test
    void contatoAgendadoParaAmanhaNaoApareceHoje() throws Exception {
        Cliente cliente = clienteComCompraHa(5, "Cliente Teste");
        String corpo = """
                {"dataDoContato": "%s", "motivo": "Retorno"}
                """.formatted(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/clientes/{clienteId}/contatos", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/contatos/hoje"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void contatosDoClienteListaTodasAsSituacoesDoMaisRecente() throws Exception {
        Cliente cliente = clienteComCompraHa(5, "Cliente Teste");
        Contato antigo = new Contato(cliente, LocalDate.now().minusDays(10), "Antigo");
        antigo.registrarExecucao(vendedor, StatusContato.realizado, null);
        contatoRepository.save(antigo);
        contatoRepository.save(new Contato(cliente, LocalDate.now(), "Recente"));

        mockMvc.perform(get("/clientes/{clienteId}/contatos", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].motivo").value("Recente"))
                .andExpect(jsonPath("$[1].status").value("realizado"));
    }
}
