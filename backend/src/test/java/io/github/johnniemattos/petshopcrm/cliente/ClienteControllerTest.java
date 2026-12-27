package io.github.johnniemattos.petshopcrm.cliente;

import io.github.johnniemattos.petshopcrm.pet.Pet;
import io.github.johnniemattos.petshopcrm.pet.PetRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de clientes: controller, serviço,
 * repositório e banco (petshop_crm_test).
 *
 * <p>{@code @Transactional}: cada teste é desfeito (rollback) ao final,
 * mantendo o banco de testes vazio entre as execuções.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClienteControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PetRepository petRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void cadastrarClienteValidoRetorna201() throws Exception {
        String corpo = """
                {"nome": "Cliente Teste", "telefone": "(00) 00000-0001"}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Cliente Teste"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.dataDeCadastro").isNotEmpty());
    }

    @Test
    void cadastrarComNomeVazioRetorna400() throws Exception {
        String corpo = """
                {"nome": "", "telefone": "(00) 00000-0001"}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.erros[0].campo").value("nome"));
    }

    @Test
    void cadastrarComCpfForaDoPadraoRetorna400() throws Exception {
        String corpo = """
                {"nome": "Cliente Teste", "telefone": "(00) 00000-0001", "cpf": "123"}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("cpf"));
    }

    @Test
    void cadastrarComCpfRepetidoRetorna409() throws Exception {
        String corpo = """
                {"nome": "Cliente Teste", "telefone": "(00) 00000-0001", "cpf": "99999999901"}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"));
    }

    @Test
    void cadastrarComJsonMalformadoRetorna400() throws Exception {
        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarClienteExistenteRetorna200() throws Exception {
        Cliente salvo = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));

        mockMvc.perform(get("/clientes/{id}", salvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(salvo.getId()))
                .andExpect(jsonPath("$.nome").value("Cliente Teste"));
    }

    @Test
    void buscarClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    void listarClientesRetornaClienteCadastrado() throws Exception {
        clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nome").value("Cliente Teste"))
                .andExpect(jsonPath("$[0].ultimaCompra").isEmpty());
    }

    @Test
    void buscaEncontraClientePorParteDoNomeSemDiferenciarMaiusculas() throws Exception {
        clienteRepository.save(new Cliente("Ana Busca Teste", "(00) 00000-0001"));
        clienteRepository.save(new Cliente("Bruno Outro", "(00) 00000-0002"));

        mockMvc.perform(get("/clientes").param("busca", "busca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ana Busca Teste"));
    }

    @Test
    void buscaEncontraClientePorDigitosDoTelefone() throws Exception {
        clienteRepository.save(new Cliente("Cliente Telefone", "(00) 98765-4321"));
        clienteRepository.save(new Cliente("Cliente Outro", "(00) 11111-2222"));

        mockMvc.perform(get("/clientes").param("busca", "987654321"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Cliente Telefone"));
    }

    @Test
    void buscaEncontraClientePeloNomeDoPet() throws Exception {
        Cliente tutor = clienteRepository.save(new Cliente("Cliente Tutor", "(00) 00000-0001"));
        clienteRepository.save(new Cliente("Cliente Sem Pet", "(00) 00000-0002"));
        Pet pet = new Pet(tutor);
        pet.setNome("Pipoca");
        petRepository.save(pet);

        mockMvc.perform(get("/clientes").param("busca", "pipo"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Cliente Tutor"));
    }

    @Test
    void listaEscondeInativosPorPadraoEMostraQuandoSolicitado() throws Exception {
        Cliente inativo = new Cliente("Cliente Inativo", "(00) 00000-0001");
        inativo.desativar();
        clienteRepository.save(inativo);

        mockMvc.perform(get("/clientes").param("busca", "inativo"))
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/clientes").param("busca", "inativo").param("incluirInativos", "true"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ativo").value(false));
    }

    @Test
    void atualizarClienteAlteraOsDados() throws Exception {
        Cliente salvo = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));
        String corpo = """
                {"nome": "Cliente Alterado", "telefone": "(00) 00000-0009", "observacoes": "Novo telefone"}
                """;

        mockMvc.perform(put("/clientes/{id}", salvo.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cliente Alterado"))
                .andExpect(jsonPath("$.telefone").value("(00) 00000-0009"))
                .andExpect(jsonPath("$.observacoes").value("Novo telefone"));
    }

    @Test
    void atualizarComCpfDeOutroClienteRetorna409() throws Exception {
        Cliente outro = new Cliente("Outro Cliente", "(00) 00000-0002");
        outro.setCpf("99999999902");
        clienteRepository.save(outro);
        Cliente salvo = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));
        String corpo = """
                {"nome": "Cliente Teste", "telefone": "(00) 00000-0001", "cpf": "99999999902"}
                """;

        mockMvc.perform(put("/clientes/{id}", salvo.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void alterarSituacaoDesativaEReativaCliente() throws Exception {
        Cliente salvo = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));

        mockMvc.perform(patch("/clientes/{id}/situacao", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(patch("/clientes/{id}/situacao", salvo.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ativo\": true}"))
                .andExpect(jsonPath("$.ativo").value(true));
    }
}
