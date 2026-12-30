# Backend — Pet Shop CRM

API REST do Pet Shop CRM. Responsável pelas regras de negócio e pelo acesso ao banco de dados PostgreSQL.

O modelo de dados está descrito em [Dicionário de Dados](../docs/dicionario-de-dados.md) e no [DER](../docs/der.md).

## Tecnologias

| Item | Versão / ferramenta |
|---|---|
| Linguagem | Java 25 (Eclipse Temurin) |
| Framework | Spring Boot 4.1 (Spring Web, Spring Data JPA, Validation) |
| Segurança | Spring Security (sessão no servidor, senhas com BCrypt) |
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
| `src/test/resources/application-test.properties` | Perfil `test`: substitui o banco por `petshop_crm_test` e desliga a geração diária de contatos |

`petshop.cors.origens-permitidas` (padrão `http://localhost:5173`): endereços autorizados a chamar a API pelo navegador (CORS), separados por vírgula. O padrão corresponde ao servidor de desenvolvimento do frontend.

`petshop.acesso.duracao` (padrão `350m`, 5h50): duração da sessão a partir do login. A alteração vale para os logins feitos após reiniciar a aplicação.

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

### Acesso

Todos os endpoints exigem login, exceto os quatro primeiros desta tabela. Sem login, a resposta é `401`.

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `GET` | `/acesso/funcionarios` | Funcionários ativos da tela de entrada (`id`, `nome`, `temSenha`) | `200 OK` | — |
| `POST` | `/acesso/primeiro-acesso` | Cria a senha do funcionário e inicia a sessão | `200 OK` | `400` senha fora do tamanho; `404` funcionário inexistente ou inativo; `409` senha já criada |
| `POST` | `/acesso/entrar` | Confere a senha e inicia a sessão | `200 OK` | `401` senha incorreta |
| `POST` | `/acesso/sair` | Encerra a sessão | `204 No Content` | — |
| `GET` | `/acesso/eu` | Funcionário da sessão atual | `200 OK` | `401` sem login |

Corpo do primeiro acesso e da entrada: `{"funcionarioId": 1, "senha": "senha-ficticia"}`. A senha tem de 4 a 30 caracteres; o banco guarda apenas o hash BCrypt.

A sessão termina 5h50 após o login, com ou sem uso. Reiniciar o backend também encerra as sessões.

Operações feitas no banco (`psql`), por não haver tela de funcionários:

```sql
-- Cadastrar um funcionário (necessário em um banco vazio, para o primeiro login)
INSERT INTO funcionario (nome, cargo) VALUES ('Funcionário Teste', 'Atendente');

-- Senha esquecida: volta ao primeiro acesso
UPDATE funcionario SET senha_hash = NULL WHERE id = 1;

-- Retirar o acesso de quem saiu da equipe
UPDATE funcionario SET ativo = FALSE WHERE id = 1;
```

**Limitação conhecida:** enquanto um funcionário não cria a senha, qualquer pessoa com acesso à tela de entrada pode criá-la em nome dele. Recomenda-se fazer o primeiro acesso de todos logo após a instalação.

### Clientes

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente | `201 Created` + cabeçalho `Location` | `400` dados inválidos; `409` CPF já cadastrado |
| `GET` | `/clientes?busca=&incluirInativos=false` | Lista ou busca clientes, em ordem alfabética, com a data da última compra | `200 OK` | — |
| `GET` | `/clientes/{id}` | Consulta um cliente | `200 OK` | `404` cliente inexistente |
| `PUT` | `/clientes/{id}` | Altera os dados de um cliente (mesmo corpo do cadastro) | `200 OK` | `400` dados inválidos; `404` cliente inexistente; `409` CPF de outro cliente |
| `PATCH` | `/clientes/{id}/situacao` | Desativa (`{"ativo": false}`) ou reativa (`{"ativo": true}`) um cliente | `200 OK` | `404` cliente inexistente |

Corpo do cadastro e da alteração:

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

Busca (`busca`), sem diferenciar maiúsculas e minúsculas:

| Conteúdo da busca | Campos comparados |
|---|---|
| Contém letras (ex.: `ana`, `pipoca`) | Nome do cliente e nome dos pets |
| Apenas números e símbolos (ex.: `98765`, `(51) 9876`) | Nome do cliente, nome dos pets, telefone (comparado só pelos dígitos) e CPF |

Clientes inativos são omitidos, exceto com `incluirInativos=true`.

Exemplo com `curl` (o arquivo `cookies.txt` guarda a sessão):

```bash
curl -c cookies.txt -X POST http://localhost:8080/acesso/entrar \
  -H "Content-Type: application/json" \
  -d '{"funcionarioId":1,"senha":"senha-ficticia"}'

curl -i -b cookies.txt -X POST http://localhost:8080/clientes \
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

### Produtos

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/produtos` | Cadastra um produto de referência | `201 Created` + cabeçalho `Location` | `400` dados inválidos; `409` código já cadastrado |
| `GET` | `/produtos` | Lista os produtos, ativos e inativos, em ordem alfabética | `200 OK` | — |
| `GET` | `/produtos/{id}` | Consulta um produto | `200 OK` | `404` produto inexistente |
| `PUT` | `/produtos/{id}` | Altera os dados de um produto (mesmo corpo do cadastro) | `200 OK` | `400` dados inválidos; `404` produto inexistente; `409` código de outro produto |
| `PATCH` | `/produtos/{id}/situacao` | Desativa (`{"ativo": false}`) ou reativa (`{"ativo": true}`) um produto | `200 OK` | `400` situação não informada; `404` produto inexistente |

Corpo do cadastro e da alteração:

```json
{
  "nome": "Ração Teste Adulto 15 kg",
  "codigo": "TST-0001",
  "categoria": "ração",
  "marca": "Marca Teste",
  "preco": 189.90
}
```

`nome` e `codigo` são obrigatórios; `codigo` é o código do produto no sistema Open e não pode se repetir. `preco` é opcional e não pode ser negativo. `atualizadoEm` é preenchido pela aplicação a cada gravação.

A alteração do código ou do preço não afeta as compras registradas, que referenciam o `id` do produto e guardam o preço praticado.

### Compras

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/compras` | Registra uma compra com seus itens | `201 Created` + cabeçalho `Location` | `400` dados inválidos ou regra violada; `404` cliente, vendedor ou produto inexistente; `409` código externo já registrado |
| `GET` | `/compras/{id}` | Consulta uma compra com seus itens | `200 OK` | `404` compra inexistente |
| `GET` | `/clientes/{clienteId}/compras` | Histórico de compras do cliente, da mais recente para a mais antiga | `200 OK` | `404` cliente inexistente |
| `GET` | `/clientes/{clienteId}/produtos-frequentes?limite=3` | Produtos que o cliente costuma levar: ordenados pelo número de compras em que aparecem; `limite` de 1 a 10 (padrão 3) | `200 OK` | `404` cliente inexistente |

Corpo do registro:

```json
{
  "clienteId": 1,
  "funcionarioId": 1,
  "dataDaCompra": "2026-12-20T10:30:00-03:00",
  "valorTotal": 212.40,
  "formaDePagamento": "pix",
  "codigoExterno": "OPEN-0001",
  "itens": [
    { "produtoId": 1, "quantidade": 1, "valorUnitario": 189.90 },
    { "produtoId": 2, "quantidade": 2, "desconto": 2.50 }
  ]
}
```

Regras:

| Campo | Regra |
|---|---|
| `clienteId`, `funcionarioId` | Obrigatórios. Vendedor inativo é aceito (registro de vendas antigas) |
| `itens` | Ao menos um item. Produto inativo é aceito |
| `itens[].quantidade` | Obrigatória, maior que zero; aceita até 3 casas decimais (produtos vendidos por peso) |
| `itens[].valorUnitario` | Opcional. Ausente: preço de referência do produto. Produto sem preço exige o valor (`400`) |
| `itens[].desconto` | Opcional (zero). Valor em reais; não pode exceder `quantidade × valorUnitario` (`400`) |
| `dataDaCompra` | Opcional. Ausente: instante do registro. Não pode estar no futuro |
| `valorTotal` | Opcional. Ausente: soma dos subtotais dos itens. Informado: gravado como total oficial da venda |
| `codigoExterno` | Opcional; código da venda no Open, único quando informado (`409`) |

A compra e os itens são gravados na mesma transação: qualquer erro desfaz o registro inteiro. O subtotal de cada item (`quantidade × valorUnitario − desconto`) é calculado, não armazenado.

### Contatos

| Método | Endereço | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `GET` | `/contatos/hoje` | Contatos pendentes de hoje e dos dias anteriores, os mais antigos primeiro, com nome e telefone do cliente | `200 OK` | — |
| `POST` | `/contatos/geracao` | Executa a geração automática de contatos e devolve a quantidade criada | `200 OK` | — |
| `POST` | `/contatos/{id}/execucao` | Registra o resultado de um contato | `200 OK` | `400` resultado inválido; `404` contato ou funcionário inexistente; `409` contato já executado |
| `POST` | `/clientes/{clienteId}/contatos` | Agenda um contato manualmente | `201 Created` | `400` data no passado; `404` cliente inexistente |
| `GET` | `/clientes/{clienteId}/contatos` | Contatos do cliente, em qualquer situação, do mais recente para o mais antigo | `200 OK` | `404` cliente inexistente |

Corpo da execução: `{"funcionarioId": 1, "resultado": "realizado", "observacoes": "Texto livre"}`. `resultado`: `realizado`, `nao_atendeu` ou `cancelado`. O sistema preenche `funcionarioId`, `realizadoEm` e `status`.

Corpo do agendamento manual: `{"dataDoContato": "2026-12-30", "motivo": "Texto livre", "observacoes": "Texto livre"}`. Todos os campos são opcionais; sem data, o contato é agendado para o dia atual.

Regras da geração automática (cliente sem compras recentes):

| Regra | Comportamento |
|---|---|
| Clientes considerados | Somente ativos |
| Critério | Última compra há mais de N dias (padrão 30). Cliente sem compras é avaliado pela data de cadastro |
| Duplicidade | Não gera contato se o cliente tiver contato pendente ou qualquer contato nos últimos N dias |
| Execução | Diariamente às 07:00 (horário de Brasília) e sob demanda em `POST /contatos/geracao` |
| Retorno do cliente | Registrar uma compra recente cancela os contatos pendentes de inatividade do cliente; compras antigas, registradas depois, não cancelam |

Configuração (`application.properties`):

| Propriedade | Padrão | Função |
|---|---|---|
| `petshop.contatos.dias-sem-compra` | `30` | Dias sem compra para gerar contato |
| `petshop.contatos.geracao-automatica` | `true` | Liga ou desliga a execução diária (desligada no perfil `test`) |
| `petshop.contatos.geracao-cron` | `0 0 7 * * *` | Horário da execução diária (expressão cron: segundo, minuto, hora, dia, mês, dia da semana) |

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
| `400` | Campo inválido (lista `erros`), JSON malformado ou regra de negócio violada (ex.: desconto maior que o valor do item) |
| `401` | Sem login, sessão encerrada ou senha incorreta |
| `404` | Recurso inexistente |
| `409` | Conflito com dados existentes ou violação de restrição do banco |

Mensagens de erro e logs não incluem dados pessoais (CPF, telefone, endereço).

## Testes

```bash
./mvnw test
```

| Tipo | Classe | Banco |
|---|---|---|
| Unitário | `ExpiracaoDaSessaoFilterTest`, `ClienteServiceTest`, `PetServiceTest`, `FuncionarioServiceTest`, `ProdutoServiceTest`, `CompraServiceTest`, `ContatoServiceTest` | Não utiliza (repositórios substituídos por mocks) |
| Integração | `AcessoControllerTest`, `ClienteControllerTest`, `PetControllerTest`, `FuncionarioControllerTest`, `ProdutoControllerTest`, `CompraControllerTest`, `ContatoControllerTest`, `CorsConfigTest` | `petshop_crm_test`; cada teste é desfeito ao final (rollback) |
| Inicialização | `PetshopCrmApplicationTests` | `petshop_crm_test` |

Os testes de integração exigem o banco `petshop_crm_test` criado e a variável `DB_PASSWORD` definida.

`AcessoControllerTest` e `CorsConfigTest` executam com os filtros de segurança. Os demais testes de integração não os aplicam: verificam os endpoints sem login.

## Estrutura

Organização por funcionalidade: cada entidade do modelo de domínio tem um pacote com todas as suas camadas.

```
src/main/java/io/github/johnniemattos/petshopcrm/
├── PetshopCrmApplication.java      classe principal
├── acesso/                         login, sessão e configuração do Spring Security
├── cliente/
│   ├── Cliente.java                entidade JPA (tabela cliente)
│   ├── ClienteRepository.java      acesso ao banco (Spring Data)
│   ├── ClienteService.java         regras de negócio
│   ├── ClienteController.java      endpoints HTTP
│   ├── ClienteRequest.java         dados de entrada (validação)
│   ├── ClienteResponse.java        dados de saída
│   ├── ClienteResumoResponse.java  linha da lista (com última compra)
│   └── SituacaoClienteRequest.java desativação e reativação
├── pet/                            mesma estrutura (Pet, PetRepository, PetService...)
├── funcionario/                    mesma estrutura
├── produto/                        mesma estrutura (ProdutoReferencia, ...)
├── compra/                         Compra e ItemDaCompra (entidades, DTOs, serviço, controller)
├── contato/                        Contato, geração automática e agendamento diário
├── config/                         configurações transversais (CORS)
└── erro/
    ├── TratadorDeErros.java        conversão de exceções em respostas HTTP
    ├── RecursoNaoEncontradoException.java
    ├── RequisicaoInvalidaException.java
    ├── CredenciaisInvalidasException.java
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
Requisição HTTP → Filtros de segurança → Controller → Service → Repository → PostgreSQL
```
