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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    @Test
    void atualizarProdutoRetorna200ComDadosAlterados() throws Exception {
        ProdutoReferencia salvo = produtoRepository.save(new ProdutoReferencia("Produto Teste", "TST-9005"));
        String corpo = """
                {"nome": "Produto Alterado", "codigo": "TST-9006", "categoria": "racao", "marca": "Marca Teste", "preco": 35.50}
                """;

        mockMvc.perform(put("/produtos/{id}", salvo.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salvo.getId()))
                .andExpect(jsonPath("$.nome").value("Produto Alterado"))
                .andExpect(jsonPath("$.codigo").value("TST-9006"))
                .andExpect(jsonPath("$.categoria").value("racao"))
                .andExpect(jsonPath("$.marca").value("Marca Teste"))
                .andExpect(jsonPath("$.preco").value(35.5));
    }

    @Test
    void atualizarMantendoOProprioCodigoRetorna200() throws Exception {
        ProdutoReferencia salvo = produtoRepository.save(new ProdutoReferencia("Produto Teste", "TST-9007"));
        String corpo = """
                {"nome": "Produto Alterado", "codigo": "TST-9007"}
                """;

        mockMvc.perform(put("/produtos/{id}", salvo.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Produto Alterado"));
    }

    @Test
    void atualizarComCodigoDeOutroProdutoRetorna409() throws Exception {
        produtoRepository.save(new ProdutoReferencia("Outro Produto", "TST-9008"));
        ProdutoReferencia salvo = produtoRepository.save(new ProdutoReferencia("Produto Teste", "TST-9009"));
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9008"}
                """;

        mockMvc.perform(put("/produtos/{id}", salvo.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizarProdutoInexistenteRetorna404() throws Exception {
        String corpo = """
                {"nome": "Produto Teste", "codigo": "TST-9010"}
                """;

        mockMvc.perform(put("/produtos/{id}", 999999).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isNotFound());
    }

    @Test
    void alterarSituacaoDesativaEReativaProduto() throws Exception {
        ProdutoReferencia salvo = produtoRepository.save(new ProdutoReferencia("Produto Teste", "TST-9011"));

        mockMvc.perform(patch("/produtos/{id}/situacao", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(patch("/produtos/{id}/situacao", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void alterarSituacaoSemInformarAtivoRetorna400() throws Exception {
        ProdutoReferencia salvo = produtoRepository.save(new ProdutoReferencia("Produto Teste", "TST-9012"));

        mockMvc.perform(patch("/produtos/{id}/situacao", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("ativo"));
    }
}
