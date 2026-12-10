# Petshop CRM

Sistema de CRM para gestão de relacionamento com clientes de um pet shop, desenvolvido como projeto de portfólio e de uso real no negócio.

## Contexto

O sistema referencia o sistema de vendas (PDV/ERP) já existente na loja, sem duplicar controle de estoque, caixa ou notas fiscais. Seu foco é: cadastro de clientes e de seus pets, histórico de compras (por referência), promoções e o fluxo de contato/relacionamento com o cliente.

## Documentação

- [Visão do Produto](docs/visao-produto.md)
- [Levantamento de Requisitos](docs/requisitos.md)
- [Roadmap](docs/roadmap.md)
- [Fluxo de Uso](docs/fluxo-de-uso.md)
- [Modelo de Domínio](docs/modelo-de-dominio.md)
- [DER Conceitual](docs/der.md) *(também disponível como imagem: [der.png](docs/der.png))*
- [Dicionário de Dados](docs/dicionario-de-dados.md) *(modelo lógico)*
- [Guia de contribuição](CONTRIBUTING.md) *(fluxo de trabalho e padrão de commits)*
- [Backend](backend/README.md): API REST (Java + Spring Boot), execução e testes.

## Status atual

## Status atual

- **Modelagem de dados:** DER conceitual e dicionário de dados (modelo lógico) concluídos, com 10 tabelas. As pendências do modelo estão registradas no final do [Dicionário de Dados](docs/dicionario-de-dados.md).
- **Banco de dados:** estrutura criada por migrações do Flyway (`backend/src/main/resources/db/migration/`); dados fictícios para desenvolvimento em [`sql/`](sql/README.md).
- **Backend:** API REST com cadastro e consulta de clientes, tratamento padronizado de erros e testes automatizados. Detalhes em [backend/README.md](backend/README.md).
- **Próxima etapa:** cadastro de pets.

## Stack (planejada)

## Stack

| Camada | Tecnologia | Situação |
|---|---|---|
| Banco de dados | PostgreSQL 18 + Flyway | Em uso |
| Backend | Java 25 + Spring Boot 4.1 (JPA/Hibernate) | Em uso |
| Testes | JUnit, Mockito, MockMvc | Em uso |
| Frontend | React | Planejado |
| Versionamento | Git + GitHub | Em uso |
| Documentação | Markdown + Mermaid | Em uso |
