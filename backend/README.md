# Backend — Pet Shop CRM

API REST do Pet Shop CRM. Responsável pelas regras de negócio e pelo acesso ao banco de dados PostgreSQL.

O modelo de dados está descrito em [Dicionário de Dados](../docs/dicionario-de-dados.md) e no [DER](../docs/der.md).

## Tecnologias

| Item | Versão / ferramenta |
|---|---|
| Linguagem | Java 25 (Eclipse Temurin) |
| Framework | Spring Boot 4.1 (Spring Web, Spring Data JPA, Validation) |
| Persistência | JPA / Hibernate 7 |
| Banco de dados | PostgreSQL 18 |
| Migrações | Flyway |
| Build | Maven (via Maven Wrapper: `mvnw` / `mvnw.cmd`) |
| Testes | JUnit, Mockito, AssertJ, MockMvc |

## Pré-requisitos

- JDK 25.
- PostgreSQL 18 em execução local, porta 5432.
- Bancos de dados criados (vazios; as tabelas são criadas pelo Flyway):

  ```sql
  CREATE DATABASE petshop_crm;       -- desenvolvimento
  CREATE DATABASE petshop_crm_test;  -- testes automatizados
  ```

- Variável de ambiente `DB_PASSWORD` com a senha do usuário `postgres`.

A senha não é registrada em nenhum arquivo do repositório. `application.properties` a obtém da variável de ambiente (`${DB_PASSWORD}`).

## Configuração

| Arquivo | Conteúdo |
|---|---|
| `src/main/resources/application.properties` | Conexão com `petshop_crm`, Flyway, Hibernate (`ddl-auto=validate`) |
| `src/test/resources/application-test.properties` | Perfil `test`: substitui o banco por `petshop_crm_test` |

`spring.jpa.hibernate.ddl-auto=validate`: o Hibernate não cria nem altera tabelas. Na inicialização, compara as entidades com as tabelas existentes e interrompe a aplicação em caso de divergência.

## Execução

Pela IDE: executar a classe `PetshopCrmApplication`, com `DB_PASSWORD` definida na configuração de execução.

Pelo terminal (Git Bash), na pasta `backend`:

```bash
./mvnw spring-boot:run
```

A API atende em `http://localhost:8080`.

Na inicialização, o Flyway aplica as migrações pendentes de `src/main/resources/db/migration/`. Detalhes sobre migrações e dados fictícios: [sql/README.md](../sql/README.md).

## Endpoints

### Clientes

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente | `201 Created` + cabeçalho `Location` | `400` dados inválidos; `409` CPF já cadastrado |
| `GET` | `/clientes` | Lista os clientes | `200 OK` | — |
| `GET` | `/clientes/{id}` | Consulta um cliente | `200 OK` | `404` cliente inexistente |

Corpo do cadastro:

```json
{
  "nome": "Cliente Teste",
  "telefone": "(00) 00000-0001",
  "cpf": "00000000001",
  "endereco": "Rua Fictícia, 100",
  "observacoes": "Texto livre"
}
```

`nome` e `telefone` são obrigatórios. `cpf` é opcional; quando informado, contém exatamente 11 dígitos.

Exemplo com `curl`:

```bash
curl -i -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Cliente Teste","telefone":"(00) 00000-0001"}'
```

### Pets

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/clientes/{clienteId}/pets` | Cadastra um pet para o cliente | `201 Created` + cabeçalho `Location` | `400` dados inválidos; `404` cliente inexistente |
| `GET` | `/clientes/{clienteId}/pets` | Lista os pets do cliente, em ordem de cadastro | `200 OK` | `404` cliente inexistente |
| `GET` | `/pets/{id}` | Consulta um pet | `200 OK` | `404` pet inexistente |

Corpo do cadastro:

```json
{
  "nome": "Pet Teste",
  "especie": "cachorro",
  "raca": "Sem raça definida",
  "porte": "médio",
  "dataDeNascimento": "2023-05-10",
  "observacoes": "Data de nascimento aproximada"
}
```

Nenhum campo é obrigatório; o corpo `{}` é aceito. `dataDeNascimento` segue o formato `AAAA-MM-DD` e não pode estar no futuro. O cadastro é permitido também para clientes inativos.

### Funcionários

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/funcionarios` | Cadastra um funcionário | `201 Created` + cabeçalho `Location` | `400` dados inválidos |
| `GET` | `/funcionarios` | Lista os funcionários | `200 OK` | — |
| `GET` | `/funcionarios/{id}` | Consulta um funcionário | `200 OK` | `404` funcionário inexistente |

Corpo do cadastro: `{"nome": "Funcionário Teste", "cargo": "Atendente"}`. `nome` é obrigatório; `cargo` é opcional e de texto livre.

## Formato de erro

Respostas de erro seguem o padrão RFC 9457 (Problem Details), com `Content-Type: application/problem+json`:

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos.",
  "instance": "/clientes",
  "erros": [
    { "campo": "nome", "mensagem": "O nome é obrigatório." }
  ]
}
```

| Status | Situação |
|---|---|
| `400` | Campo inválido (lista `erros`) ou JSON malformado |
| `404` | Recurso inexistente |
| `409` | Conflito com dados existentes ou violação de restrição do banco |

Mensagens de erro e logs não incluem dados pessoais (CPF, telefone, endereço).

## Testes

```bash
./mvnw test
```

| Tipo | Classe | Banco |
|---|---|---|
| Unitário | `ClienteServiceTest`, `PetServiceTest`, `FuncionarioServiceTest` | Não utiliza (repositórios substituídos por mocks) |
| Integração | `ClienteControllerTest`, `PetControllerTest`, `FuncionarioControllerTest` | `petshop_crm_test`; cada teste é desfeito ao final (rollback) |
| Inicialização | `PetshopCrmApplicationTests` | `petshop_crm_test` |

Os testes de integração exigem o banco `petshop_crm_test` criado e a variável `DB_PASSWORD` definida.

## Estrutura

Organização por funcionalidade: cada entidade do modelo de domínio tem um pacote com todas as suas camadas.

```
src/main/java/io/github/johnniemattos/petshopcrm/
├── PetshopCrmApplication.java      classe principal
├── cliente/
│   ├── Cliente.java                entidade JPA (tabela cliente)
│   ├── ClienteRepository.java      acesso ao banco (Spring Data)
│   ├── ClienteService.java         regras de negócio
│   ├── ClienteController.java      endpoints HTTP
│   ├── ClienteRequest.java         dados de entrada (validação)
│   └── ClienteResponse.java        dados de saída
├── pet/                            mesma estrutura (Pet, PetRepository, PetService...)
├── funcionario/                    mesma estrutura
└── erro/
    ├── TratadorDeErros.java        conversão de exceções em respostas HTTP
    ├── RecursoNaoEncontradoException.java
    └── ConflitoException.java

src/main/resources/
├── application.properties
└── db/migration/                   migrações do Flyway (V1__..., V2__...)

src/test/java/...                   mesma estrutura de pacotes do código principal
src/test/resources/
└── application-test.properties
```

Camadas de uma funcionalidade:

```
Requisição HTTP → Controller → Service → Repository → PostgreSQL
```
