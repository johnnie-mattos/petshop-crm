package io.github.johnniemattos.petshopcrm.compra;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de compras (banco petshop_crm_test).
 * Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CompraControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private ProdutoReferenciaRepository produtoRepository;

    private MockMvc mockMvc;
    private Cliente cliente;
    private Funcionario vendedor;
    private ProdutoReferencia produto;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        cliente = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));
        vendedor = funcionarioRepository.save(new Funcionario("Funcionario Teste"));
        ProdutoReferencia novo = new ProdutoReferencia("Produto Teste", "TST-9101");
        novo.setPreco(new BigDecimal("10.00"));
        produto = produtoRepository.save(novo);
    }

    private ResultActions registrar(String corpo) throws Exception {
        return mockMvc.perform(post("/compras").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    /** Compra com um item de 2 unidades, desconto de 1,00 e campos extras opcionais. */
    private String compraComUmItem(String extras) {
        return """
                {"clienteId": %d, "funcionarioId": %d, %s
                 "itens": [{"produtoId": %d, "quantidade": 2, "desconto": 1.00}]}
                """.formatted(cliente.getId(), vendedor.getId(), extras, produto.getId());
    }

    @Test
    void registrarCompraRetorna201ComItensETotalCalculado() throws Exception {
        registrar(compraComUmItem(""))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clienteId").value(cliente.getId()))
                .andExpect(jsonPath("$.funcionarioId").value(vendedor.getId()))
                .andExpect(jsonPath("$.valorTotal").value(19.0))
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].valorUnitario").value(10.0))
                .andExpect(jsonPath("$.itens[0].subtotal").value(19.0))
                .andExpect(jsonPath("$.itens[0].produtoNome").value("Produto Teste"));
    }

    @Test
    void registrarCompraSemItensRetorna400() throws Exception {
        String corpo = """
                {"clienteId": %d, "funcionarioId": %d, "itens": []}
                """.formatted(cliente.getId(), vendedor.getId());

        registrar(corpo)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("itens"));
    }

    @Test
    void registrarCompraComQuantidadeZeroRetorna400() throws Exception {
        String corpo = """
                {"clienteId": %d, "funcionarioId": %d,
                 "itens": [{"produtoId": %d, "quantidade": 0}]}
                """.formatted(cliente.getId(), vendedor.getId(), produto.getId());

        registrar(corpo)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("itens[0].quantidade"));
    }

    @Test
    void registrarCompraComDescontoMaiorQueValorBrutoRetorna400() throws Exception {
        String corpo = """
                {"clienteId": %d, "funcionarioId": %d,
                 "itens": [{"produtoId": %d, "quantidade": 1, "desconto": 50.00}]}
                """.formatted(cliente.getId(), vendedor.getId(), produto.getId());

        registrar(corpo)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void registrarCompraComProdutoInexistenteRetorna404() throws Exception {
        String corpo = """
                {"clienteId": %d, "funcionarioId": %d,
                 "itens": [{"produtoId": 999999, "quantidade": 1}]}
                """.formatted(cliente.getId(), vendedor.getId());

        registrar(corpo).andExpect(status().isNotFound());
    }

    @Test
    void registrarCompraComCodigoExternoRepetidoRetorna409() throws Exception {
        String corpo = compraComUmItem("\"codigoExterno\": \"OPEN-TST-9101\",");

        registrar(corpo).andExpect(status().isCreated());
        registrar(corpo).andExpect(status().isConflict());
    }

    @Test
    void historicoRetornaComprasDoClienteDaMaisRecenteParaAMaisAntiga() throws Exception {
        registrar(compraComUmItem("\"dataDaCompra\": \"2026-01-10T10:00:00-03:00\", \"formaDePagamento\": \"antiga\","))
                .andExpect(status().isCreated());
        registrar(compraComUmItem("\"dataDaCompra\": \"2026-06-10T10:00:00-03:00\", \"formaDePagamento\": \"recente\","))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/clientes/{clienteId}/compras", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].formaDePagamento").value("recente"))
                .andExpect(jsonPath("$[1].formaDePagamento").value("antiga"));
    }

    @Test
    void historicoDeClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{clienteId}/compras", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarCompraInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/compras/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    void produtosFrequentesOrdenadosPeloNumeroDeCompras() throws Exception {
        ProdutoReferencia outro = new ProdutoReferencia("Produto Ocasional", "TST-9102");
        outro.setPreco(new BigDecimal("5.00"));
        outro = produtoRepository.save(outro);
        String compraComDoisProdutos = """
                {"clienteId": %d, "funcionarioId": %d,
                 "itens": [{"produtoId": %d, "quantidade": 1}, {"produtoId": %d, "quantidade": 1}]}
                """.formatted(cliente.getId(), vendedor.getId(), produto.getId(), outro.getId());

        registrar(compraComUmItem("")).andExpect(status().isCreated());
        registrar(compraComDoisProdutos).andExpect(status().isCreated());

        mockMvc.perform(get("/clientes/{clienteId}/produtos-frequentes", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Produto Teste"))
                .andExpect(jsonPath("$[0].vezesComprado").value(2))
                .andExpect(jsonPath("$[1].nome").value("Produto Ocasional"))
                .andExpect(jsonPath("$[1].vezesComprado").value(1));
    }

    @Test
    void produtosFrequentesDeClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{clienteId}/produtos-frequentes", 999999))
                .andExpect(status().isNotFound());
    }
}
