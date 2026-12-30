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

## Status atual

- **Backend:** API REST com login por funcionário; cadastro, edição e desativação de clientes e produtos; busca de clientes; cadastro de pets e funcionários; registro de compras com histórico e produtos frequentes do cliente; contatos do dia com geração automática ("cliente sem compras recentes") e agendamento manual. Tratamento padronizado de erros e testes automatizados. Detalhes em [backend/README.md](backend/README.md).
- **Frontend:** telas Entrada, Contatos do dia, Clientes, Ficha do cliente, Registrar compra e Produtos. Detalhes em [frontend/README.md](frontend/README.md).
- **Próximas etapas:** instalação na loja; importação das vendas do Open. A tela de funcionários acompanhará o planner.

## Stack

- Banco de dados: PostgreSQL, com migrações Flyway
- Backend: Java, Spring Boot e Spring Security
- Frontend: React, TypeScript e Mantine
