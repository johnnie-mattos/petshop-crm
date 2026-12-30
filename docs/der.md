# DER — Diagrama Entidade-Relacionamento (conceitual)

Versão atual, **com a entidade `Pet`**. O diagrama usa a sintaxe [Mermaid](https://mermaid.js.org/), que o GitHub renderiza automaticamente. Por ser texto, cada mudança aparece no histórico do Git, linha a linha.

**Como ler a notação de cardinalidade:** `||` = exatamente um · `o|` = zero ou um · `o{` = zero ou muitos · `|{` = um ou muitos.

> Os tipos mostrados (`numero`, `texto`, `data`, `logico`) são genéricos, de propósito: os tipos exatos do PostgreSQL (`VARCHAR`, `NUMERIC`, `TIMESTAMPTZ`...) são definidos na etapa seguinte, no Dicionário de Dados.

```mermaid
erDiagram
    CLIENTE ||--o{ PET : "possui"
    CLIENTE ||--o{ COMPRA : "faz"
    FUNCIONARIO ||--o{ COMPRA : "realiza"
    COMPRA ||--|{ ITEM_DA_COMPRA : "possui"
    PRODUTO_REFERENCIA ||--o{ ITEM_DA_COMPRA : "referenciado em"
    PRODUTO_REFERENCIA }o--o{ PROMOCAO : "participa de"
    CLIENTE ||--o{ CONTATO : "recebe"
    FUNCIONARIO |o--o{ CONTATO : "atende (opcional)"
    CONTATO |o--o{ TAREFA : "pode gerar (opcional)"
    FUNCIONARIO |o--o{ TAREFA : "executa (opcional)"
    CLIENTE |o--o{ TAREFA : "relacionada a (opcional)"

    CLIENTE {
        numero id PK
        texto nome
        texto telefone
        texto cpf
        texto endereco
        texto observacoes
        data data_de_cadastro
        logico ativo
    }

    PET {
        numero id PK
        texto nome
        texto especie
        texto raca
        texto porte
        data data_de_nascimento
        texto observacoes
        logico ativo
    }

    FUNCIONARIO {
        numero id PK
        texto nome
        texto cargo
        logico ativo
        texto senha_hash
    }

    COMPRA {
        numero id PK
        data data
        numero valor_total
        texto forma_de_pagamento
        texto codigo_externo
        data atualizado_em
    }

    ITEM_DA_COMPRA {
        numero id PK
        numero compra
        numero produto
        numero quantidade
        numero valor_unitario
        numero desconto
    }

    PRODUTO_REFERENCIA {
        numero id PK
        texto nome
        texto categoria
        texto marca
        numero preco
        texto codigo
        logico ativo
        data atualizado_em
    }

    PROMOCAO {
        numero id PK
        texto nome
        data data_de_inicio
        data data_de_termino
        texto descricao
        numero percentual_de_desconto
        logico ativa
    }

    CONTATO {
        numero id PK
        data data
        data realizado_em
        texto motivo
        texto status
        texto observacoes
    }

    TAREFA {
        numero id PK
        texto titulo
        data data
        data concluida_em
        texto status
        texto observacoes
    }
```

## Relacionamentos

| Entidade A | Cardinalidade | Entidade B | Leitura |
|---|---|---|---|
| Cliente | 1:N | **Pet** *(novo)* | Um cliente possui zero ou mais pets; cada pet pertence a exatamente um cliente. |
| Cliente | 1:N | Compra | Um cliente faz várias compras; cada compra é de um cliente. |
| Funcionário | 1:N | Compra | Um funcionário realiza várias compras (vendas); cada compra tem um funcionário responsável. |
| Compra | 1:N | Item da Compra | Uma compra tem um ou mais itens; cada item pertence a uma compra. |
| Produto Referência | 1:N | Item da Compra | Um produto pode aparecer em vários itens; cada item refere-se a um produto. |
| Produto Referência | N:N | Promoção | Um produto pode estar em várias promoções e uma promoção pode envolver vários produtos. |
| Cliente | 1:N | Contato | Um cliente pode receber vários contatos. |
| Funcionário | 1:N (opcional) | Contato | Um funcionário atende vários contatos; um contato pode ainda não ter funcionário (criado automaticamente). |
| Contato | 1:N (opcional) | Tarefa | Um contato pode gerar várias tarefas; uma tarefa pode existir sem contato de origem. |
| Funcionário | 1:N (opcional) | Tarefa | Um funcionário executa várias tarefas; uma tarefa pode ainda não ter responsável. |
| Cliente | 1:N (opcional) | Tarefa | Uma tarefa pode, ou não, estar relacionada a um cliente. |

## Notas

- **O que mudou nesta versão:** entidade `Pet` e relacionamento Cliente 1:N Pet. Padronizado o nome `Tarefas` → `Tarefa` (singular, como as demais entidades). A relação Compra → Item da Compra passou a `|{` (um ou muitos), fiel ao DER original, em que uma compra sempre tem ao menos um item.
- **Atributo `ativo` em Cliente (acrescentado):** indica se o cliente continua sendo atendido. Clientes inativos não geram contatos automáticos e permanecem no histórico. Não constava na primeira versão do DER.
- **Atributo `senha_hash` em Funcionário (acrescentado):** hash da senha de acesso ao sistema, vazio até o primeiro acesso. O login utiliza o próprio funcionário, sem uma entidade de usuário. Não constava na primeira versão do DER.
- **Atributos opcionais do Pet:** `nome`, `especie`, `raca`, `porte`, `data_de_nascimento` e `observacoes` são opcionais (ver [Requisitos](requisitos.md)). O DER conceitual não mostra obrigatoriedade; ela é registrada no [Dicionário de Dados](dicionario-de-dados.md).
- **Relacionamento N:N (Produto Referência × Promoção):** no modelo lógico ele se transforma na tabela associativa `produto_promocao`, definida no [Dicionário de Dados](dicionario-de-dados.md). A primeira versão do desenho indicava "zero ou um" no lado Promoção; a cardinalidade correta é "zero ou muitos" nos dois lados, pois um produto pode participar de várias promoções ao longo do tempo.
- **Atributo `codigo_externo` em Compra (acrescentado):** identificador da venda no sistema Open, que permite referenciar a venda de origem e evitar registros duplicados. Não constava na primeira versão do DER.
- **Funcionário opcional em Contato:** o contato é criado automaticamente pelas regras do sistema, sem responsável; o funcionário passa a ser registrado quando executa o contato. A primeira versão do desenho indicava exatamente um funcionário. Atributo `realizado_em` acrescentado (instante da execução); `data` indica o dia previsto do contato.
- **Atributos `compra` e `produto` em Item da Compra:** no DER original eles já aparecem como atributos; no modelo lógico serão as chaves estrangeiras que ligam o item à compra e ao produto.
- **Cardinalidade Item da Compra × Produto Referência:** um item refere-se a exatamente um produto, e um produto pode aparecer em zero ou muitos itens. A primeira versão do desenho indicava "um ou muitos" no lado Produto Referência; a cardinalidade correta é "exatamente um".
- **Tarefa:** a relação com Funcionário também é opcional (tarefa sem responsável definido). A relação com Contato é opcional (uma tarefa pode existir sem contato de origem, uso previsto no planner), assim como a relação com Cliente. A primeira versão do desenho ligava Contato e Tarefa com um losango (símbolo de composição), que não corresponde à regra de negócio ("o contato pode gerar uma tarefa") e foi substituído pela cardinalidade 1:N opcional. Atributo `concluida_em` acrescentado (instante da conclusão); `data` indica o dia previsto.
- **Imagem do diagrama:** [`der.png`](der.png) é uma imagem gerada a partir do diagrama deste arquivo, já com a entidade `Pet`. Se o diagrama mudar, este arquivo (`der.md`) é a referência: a imagem deve ser gerada de novo a partir dele.

![DER conceitual](der.png)
