package io.github.johnniemattos.petshopcrm.funcionario;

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
 * Testes de integração dos endpoints de funcionários (banco petshop_crm_test).
 * Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FuncionarioControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void cadastrarFuncionarioRetorna201() throws Exception {
        String corpo = """
                {"nome": "Funcionario Teste", "cargo": "Atendente"}
                """;

        mockMvc.perform(post("/funcionarios").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Funcionario Teste"))
                .andExpect(jsonPath("$.cargo").value("Atendente"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void cadastrarFuncionarioComNomeVazioRetorna400() throws Exception {
        String corpo = """
                {"nome": "", "cargo": "Atendente"}
                """;

        mockMvc.perform(post("/funcionarios").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("nome"));
    }

    @Test
    void buscarFuncionarioPorIdRetorna200() throws Exception {
        Funcionario salvo = funcionarioRepository.save(new Funcionario("Funcionario Teste"));

        mockMvc.perform(get("/funcionarios/{id}", salvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Funcionario Teste"));
    }

    @Test
    void buscarFuncionarioInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/funcionarios/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void listarFuncionariosRetornaCadastrado() throws Exception {
        funcionarioRepository.save(new Funcionario("Funcionario Teste"));

        mockMvc.perform(get("/funcionarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Funcionario Teste"));
    }
}
