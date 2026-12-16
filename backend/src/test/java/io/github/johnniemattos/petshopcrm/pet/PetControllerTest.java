package io.github.johnniemattos.petshopcrm.pet;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import io.github.johnniemattos.petshopcrm.cliente.ClienteRepository;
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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração dos endpoints de pets (banco petshop_crm_test).
 * Cada teste é desfeito ao final (rollback).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PetControllerTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PetRepository petRepository;

    private MockMvc mockMvc;
    private Cliente cliente;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        cliente = clienteRepository.save(new Cliente("Cliente Teste", "(00) 00000-0001"));
    }

    @Test
    void cadastrarPetRetorna201() throws Exception {
        String corpo = """
                {"nome": "Pet Teste", "especie": "cachorro", "porte": "pequeno", "dataDeNascimento": "2023-05-10"}
                """;

        mockMvc.perform(post("/clientes/{clienteId}/pets", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clienteId").value(cliente.getId()))
                .andExpect(jsonPath("$.nome").value("Pet Teste"))
                .andExpect(jsonPath("$.dataDeNascimento").value("2023-05-10"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void cadastrarPetSemNenhumDadoRetorna201() throws Exception {
        mockMvc.perform(post("/clientes/{clienteId}/pets", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").isEmpty());
    }

    @Test
    void cadastrarPetParaClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(post("/clientes/{clienteId}/pets", 999999)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cadastrarPetComNascimentoNoFuturoRetorna400() throws Exception {
        String corpo = """
                {"nome": "Pet Teste", "dataDeNascimento": "%s"}
                """.formatted(LocalDate.now().plusDays(10));

        mockMvc.perform(post("/clientes/{clienteId}/pets", cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("dataDeNascimento"));
    }

    @Test
    void listarPetsRetornaSomenteOsDoCliente() throws Exception {
        Cliente outro = clienteRepository.save(new Cliente("Cliente Teste 2", "(00) 00000-0002"));
        petRepository.save(novoPet(cliente, "Pet A"));
        petRepository.save(novoPet(cliente, "Pet B"));
        petRepository.save(novoPet(outro, "Pet C"));

        mockMvc.perform(get("/clientes/{clienteId}/pets", cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Pet A"))
                .andExpect(jsonPath("$[1].nome").value("Pet B"));
    }

    @Test
    void listarPetsDeClienteInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/clientes/{clienteId}/pets", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarPetPorIdRetorna200() throws Exception {
        Pet salvo = petRepository.save(novoPet(cliente, "Pet Teste"));

        mockMvc.perform(get("/pets/{id}", salvo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Pet Teste"))
                .andExpect(jsonPath("$.clienteId").value(cliente.getId()));
    }

    @Test
    void buscarPetInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/pets/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    private Pet novoPet(Cliente tutor, String nome) {
        Pet pet = new Pet(tutor);
        pet.setNome(nome);
        return pet;
    }
}
