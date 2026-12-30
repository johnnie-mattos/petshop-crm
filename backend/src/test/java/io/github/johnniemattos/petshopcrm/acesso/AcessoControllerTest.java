package io.github.johnniemattos.petshopcrm.acesso;

import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração do acesso ao sistema, com os filtros de segurança ativos
 * (banco petshop_crm_test). Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AcessoControllerTest {

    private static final String SENHA = "senha-teste";

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    private MockMvc mockMvc;
    private Funcionario funcionario;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        funcionario = funcionarioRepository.save(new Funcionario("Funcionário Teste Acesso"));
    }

    @Test
    void semLoginRetorna401() throws Exception {
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Acesso não autorizado"));
        mockMvc.perform(get("/acesso/eu"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listaDeEntradaEhPublicaEOmiteInativos() throws Exception {
        Funcionario inativo = new Funcionario("Funcionário Teste Inativo");
        inativo.desativar();
        funcionarioRepository.save(inativo);

        mockMvc.perform(get("/acesso/funcionarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Funcionário Teste Acesso')].temSenha").value(false))
                .andExpect(jsonPath("$[?(@.nome == 'Funcionário Teste Inativo')]").isEmpty());
    }

    @Test
    void primeiroAcessoCriaSenhaELiberaOSistema() throws Exception {
        MockHttpSession sessao = sessaoDe(enviar("/acesso/primeiro-acesso", SENHA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Funcionário Teste Acesso")));

        assertThat(funcionario.getSenhaHash()).isNotNull().doesNotContain(SENHA);
        mockMvc.perform(get("/clientes").session(sessao)).andExpect(status().isOk());
        mockMvc.perform(get("/acesso/eu").session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(funcionario.getId()));
    }

    @Test
    void primeiroAcessoComSenhaJaCriadaRetorna409() throws Exception {
        enviar("/acesso/primeiro-acesso", SENHA).andExpect(status().isOk());

        enviar("/acesso/primeiro-acesso", "outra-senha").andExpect(status().isConflict());
    }

    @Test
    void senhaCurtaRetorna400() throws Exception {
        enviar("/acesso/primeiro-acesso", "123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("senha"));
    }

    @Test
    void entrarConfereASenha() throws Exception {
        enviar("/acesso/primeiro-acesso", SENHA).andExpect(status().isOk());

        enviar("/acesso/entrar", "senha-errada")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Senha incorreta."));
        enviar("/acesso/entrar", SENHA).andExpect(status().isOk());
    }

    @Test
    void entrarSemSenhaCriadaRetorna401() throws Exception {
        enviar("/acesso/entrar", SENHA).andExpect(status().isUnauthorized());
    }

    @Test
    void funcionarioInativoNaoEntra() throws Exception {
        enviar("/acesso/primeiro-acesso", SENHA).andExpect(status().isOk());
        funcionario.desativar();

        enviar("/acesso/entrar", SENHA).andExpect(status().isUnauthorized());
    }

    @Test
    void sairEncerraASessao() throws Exception {
        MockHttpSession sessao = sessaoDe(enviar("/acesso/primeiro-acesso", SENHA));

        mockMvc.perform(post("/acesso/sair").session(sessao)).andExpect(status().isNoContent());

        assertThat(sessao.isInvalid()).isTrue();
    }

    private ResultActions enviar(String endereco, String senha) throws Exception {
        String corpo = """
                {"funcionarioId": %d, "senha": "%s"}
                """.formatted(funcionario.getId(), senha);
        return mockMvc.perform(post(endereco).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private MockHttpSession sessaoDe(ResultActions resultado) {
        return (MockHttpSession) resultado.andReturn().getRequest().getSession(false);
    }
}
