package io.github.johnniemattos.petshopcrm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifica se a aplicação inicia: conexão com o banco, migrações do Flyway
 * e validação das entidades contra as tabelas.
 */
@SpringBootTest
@ActiveProfiles("test")
class PetshopCrmApplicationTests {

	@Test
	void contextLoads() {
	}
}