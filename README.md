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

- **Backend:** API REST com cadastro de clientes, pets, funcionários e produtos; registro de compras com histórico do cliente; contatos do dia com geração automática ("cliente sem compras recentes"). Tratamento padronizado de erros e 67 testes automatizados. Detalhes em [backend/README.md](backend/README.md).
- **Próxima etapa:** interface web (React).

## Stack (planejada)

- Banco de dados: PostgreSQL
- Backend: a definir
- Frontend: a definir
