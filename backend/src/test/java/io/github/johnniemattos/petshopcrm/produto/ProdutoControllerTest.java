package io.github.johnniemattos.petshopcrm.produto;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de produtos (banco petshop_crm_test).
 * Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProdutoControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ProdutoReferenciaRepository produtoRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void cadastrarProdutoRetorna201() throws Exception {
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9001", "categoria": "racao", "preco": 29.90}
                """;

        mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigo").value("TST-9001"))
                .andExpect(jsonPath("$.preco").value(29.9))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.atualizadoEm").isNotEmpty());
    }

    @Test
    void cadastrarProdutoSemPrecoRetorna201() throws Exception {
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9002"}
                """;

        mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.preco").isEmpty());
    }

    @Test
    void cadastrarProdutoComCodigoRepetidoRetorna409() throws Exception {
        produtoRepository.save(new ProdutoReferencia("Produto Existente", "TST-9003"));
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9003"}
                """;

        mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"));
    }

    @Test
    void cadastrarProdutoComPrecoNegativoRetorna400() throws Exception {
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9004", "preco": -5}
                """;

        mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("preco"));
    }

    @Test
    void cadastrarProdutoSemCodigoRetorna400() throws Exception {
        String corpo = """
                {"nome": "Produto Teste"}
                """;

        mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("codigo"));
    }

    @Test
    void buscarProdutoInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/produtos/{id}", 999999))
                .andExpect(status().isNotFound());
    }
}
