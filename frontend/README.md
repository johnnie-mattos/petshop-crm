# Frontend — Pet Shop CRM

Interface web do Pet Shop CRM. Consome a API REST do [backend](../backend/README.md); não acessa o banco de dados diretamente.

## Tecnologias

| Item | Ferramenta | Função |
|---|---|---|
| Linguagem | TypeScript | JavaScript com tipos; os tipos espelham os DTOs da API |
| Biblioteca de interface | React 19 | Telas compostas por componentes |
| Build e servidor de desenvolvimento | Vite 8 | Criação do projeto, recarga automática, empacotamento |
| Componentes visuais | Mantine 9 | Layout, botões, campos, listas, notificações |
| Dados da API | TanStack Query 5 | Requisições, cache, estados de carregamento e erro |
| Rotas | React Router 8 | Navegação entre telas sem recarregar a página |
| Ícones | Tabler Icons | Ícones da interface |

## Pré-requisitos

- Node.js 26 LTS (inclui o `npm`).
- Backend em execução em `http://localhost:8080`, com CORS liberado para `http://localhost:5173` (configuração padrão do backend).

## Execução

Na pasta `frontend`:

```bash
npm install      # instala as dependências (apenas na primeira vez ou após mudanças no package.json)
npm run dev      # servidor de desenvolvimento em http://localhost:5173
```

| Comando | Função |
|---|---|
| `npm run dev` | Servidor de desenvolvimento, com recarga automática ao salvar arquivos |
| `npm run build` | Verificação de tipos (TypeScript) e geração da versão de produção em `dist/` |
| `npm run preview` | Serve localmente o conteúdo de `dist/` |
| `npm run lint` | Análise estática do código (Oxlint) |

## Configuração

| Variável | Padrão | Função |
|---|---|---|
| `VITE_API_URL` | `http://localhost:8080` | Endereço da API |

Para alterar, copiar `.env.example` para `.env.local` e editar o valor. Arquivos `.env.local` não são versionados.

## Estrutura

```
frontend/
├── index.html                 página única carregada pelo navegador
├── package.json               dependências e comandos (equivalente ao pom.xml)
├── vite.config.ts             configuração do Vite
├── postcss.config.cjs         configuração exigida pelo Mantine
├── public/                    arquivos servidos sem processamento (ícone)
└── src/
    ├── main.tsx               ponto de entrada: provedores (tema, cache, acesso, rotas)
    ├── App.tsx                estrutura da tela: barra superior, menu lateral, rotas
    ├── api/                   comunicação com o backend
    │   ├── http.ts            função de requisição e tratamento de erros (Problem Details)
    │   ├── tipos.ts           tipos dos dados da API
    │   ├── acesso.ts          login, primeiro acesso e saída
    │   ├── contatos.ts        endpoints de contatos
    │   ├── clientes.ts        endpoints de clientes
    │   ├── compras.ts         registro de compra
    │   ├── produtos.ts        endpoints de produtos
    │   └── funcionarios.ts    endpoints de funcionários
    ├── componentes/           partes reutilizáveis de tela
    │   ├── CabecalhoDaPagina.tsx  ícone, título e ações de cada página
    │   ├── CartaoIndicador.tsx    número em destaque com borda colorida
    │   ├── Logotipo.tsx           marca exibida no menu lateral
    │   ├── CartaoContato.tsx  um contato pendente, com ações
    │   ├── ProdutosFrequentes.tsx
    │   ├── BotaoWhatsApp.tsx
    │   ├── FuncionarioAtual.tsx   nome de quem entrou e botão Sair
    │   ├── FormularioCliente.tsx      janela de cadastro e alteração de cliente
    │   ├── FormularioPet.tsx          janela de cadastro de pet
    │   ├── FormularioProduto.tsx      janela de cadastro e alteração de produto
    │   ├── SeletorCliente.tsx         campo de busca e escolha de cliente
    │   ├── TabelaItensDaCompra.tsx    itens da compra em edição
    │   └── FormularioAgendamento.tsx  janela de agendamento manual de contato
    ├── contexto/
    │   └── AcessoContexto.tsx   funcionário que entrou no sistema, compartilhado entre telas
    ├── estilos/
    │   ├── tema.ts            paleta de cores e tipografia (tema do Mantine)
    │   └── layout.module.css  estilos do menu lateral e do fundo das páginas
    ├── paginas/               uma tela por rota
    │   ├── Entrar.tsx         tela de entrada (nome e senha)
    │   ├── ContatosDoDia.tsx
    │   ├── Clientes.tsx       lista e busca de clientes
    │   ├── FichaCliente.tsx   ficha do cliente (abas)
    │   ├── ficha/             conteúdo de cada aba da ficha
    │   │   ├── SecaoDados.tsx
    │   │   ├── SecaoPets.tsx
    │   │   ├── SecaoCompras.tsx
    │   │   └── SecaoContatos.tsx
    │   ├── Produtos.tsx       lista, cadastro e alteração de produtos
    │   ├── RegistrarCompra.tsx  registro de compra com itens
    │   └── EmConstrucao.tsx   página provisória das telas ainda não implementadas
    └── utils/
        ├── calculoCompra.ts   subtotal, total e validação dos itens da compra
        └── formatacao.ts      datas, moeda, CPF, atraso em dias, link do WhatsApp
```

## Telas

| Rota | Tela | Situação | Endpoints utilizados |
|---|---|---|---|
| `/` | Contatos do dia | Implementada | `GET /contatos/hoje`, `POST /contatos/geracao`, `POST /contatos/{id}/execucao`, `GET /clientes/{id}/produtos-frequentes` |
| `/clientes` | Clientes | Implementada | `GET /clientes?busca=&incluirInativos=`, `POST /clientes` |
| `/clientes/:id` | Ficha do cliente | Implementada | `GET /clientes/{id}`, `PUT /clientes/{id}`, `PATCH /clientes/{id}/situacao`, `GET` e `POST /clientes/{id}/pets`, `GET /clientes/{id}/compras`, `GET` e `POST /clientes/{id}/contatos`, `GET /clientes/{id}/produtos-frequentes` |
| `/compras/nova` | Registrar compra | Implementada | `POST /compras`, `GET /clientes?busca=`, `GET /clientes/{id}`, `GET /funcionarios`, `GET` e `POST /produtos` |
| `/produtos` | Produtos | Implementada | `GET` e `POST /produtos`, `PUT /produtos/{id}`, `PATCH /produtos/{id}/situacao` |
| (sem login) | Entrada | Implementada | `GET /acesso/eu`, `GET /acesso/funcionarios`, `POST /acesso/primeiro-acesso`, `POST /acesso/entrar` |
| (barra superior) | Funcionário atual | Implementado | `POST /acesso/sair` |

### Entrada

- Exibida em qualquer endereço enquanto não houver login.
- O funcionário escolhe o próprio nome e informa a senha. Não há nome de usuário para memorizar.
- No primeiro acesso, o funcionário cria a senha (de 4 a 30 caracteres, digitada duas vezes) e entra em seguida.
- A sessão dura 5h50 a partir do login. Ao terminar durante o uso, a entrada aparece sobre a tela atual, e o que estava sendo digitado é preservado.

### Contatos do dia

- Indicadores no topo: total de contatos pendentes, previstos para hoje e atrasados.
- Lista os contatos pendentes de hoje e dos dias anteriores; contatos de dias anteriores exibem a indicação "Atrasado N dias" e borda laranja.
- Para cada contato: nome, telefone, botão de conversa no WhatsApp, motivo, data prevista e até 3 produtos que o cliente costuma levar (número de compras e última compra no balão de ajuda).
- Ações: Realizado, Não atendeu e Cancelar, com observação opcional, registradas em nome do funcionário que entrou no sistema. Após o registro, o contato sai da lista.
- "Gerar contatos" executa a geração automática sob demanda (a geração diária ocorre no backend).

### Clientes

- Busca única por nome, telefone, CPF ou nome do pet. A consulta à API ocorre 300 ms após a última tecla digitada.
- Clientes inativos ficam ocultos; o seletor "Mostrar inativos" os inclui na lista.
- Colunas: nome, telefone com botão do WhatsApp, data da última compra ("Nunca comprou" quando não há compras) e situação.
- Paginação de 10 clientes por página, feita no navegador sobre o resultado da busca.
- "Novo cliente" abre o formulário de cadastro; após salvar, a ficha do novo cliente é aberta.

### Ficha do cliente

Cabeçalho com nome, situação, botão do WhatsApp e as ações Registrar compra, Editar e Desativar (ou Reativar, para cliente inativo). A desativação pede confirmação; o histórico é mantido.

| Aba | Conteúdo |
|---|---|
| Dados | Telefone, CPF, data de cadastro, endereço, observações e produtos que o cliente costuma levar |
| Pets | Cartões com espécie, raça, porte, data de nascimento com idade aproximada e observações; botão "Novo pet" (nenhum campo obrigatório) |
| Compras | Compras da mais recente para a mais antiga, com data, vendedor, forma de pagamento, quantidade de itens e valor total; ao abrir, a tabela de itens. Valores não informados aparecem como "—" |
| Contatos | Todos os contatos do cliente, em qualquer situação, com data prevista, motivo, situação, funcionário, data de realização e observações; botão "Agendar contato" (desabilitado para cliente inativo) |

As abas carregam seus dados somente quando abertas. O parâmetro `?aba=` (`dados`, `pets`, `compras` ou `contatos`) define a aba inicial.

### Registrar compra

Aberta pelo menu (`/compras/nova`) ou pela ficha do cliente (`/compras/nova?cliente=ID`), neste caso com o cliente já escolhido.

- **Cliente:** busca por nome, telefone, CPF ou nome do pet, feita pela API.
- **Vendedor:** funcionário que entrou no sistema, com possibilidade de troca. Funcionários inativos aparecem ao final da lista, para o registro de compras antigas.
- **Data:** instante do registro ("Agora") ou outra data e hora. Datas futuras não são aceitas.
- **Forma de pagamento** e **código da venda no Open:** opcionais. A forma de pagamento sugere valores e aceita texto livre. O código impede o registro repetido da mesma venda.
- **Itens:** busca por nome ou código, sem distinção de acentos. A tecla Enter adiciona o primeiro resultado; um produto já incluído tem a quantidade somada em 1. Quantidade (até 3 casas decimais, para venda a granel), valor unitário e desconto são alteráveis.
- **Preço:** preenchido com o preço de referência do produto. Só precisa ser informado quando o produto não tem preço. A alteração vale para a compra, não para o cadastro do produto.
- **Novo produto:** cadastro rápido (nome, código no Open e preço opcional), com inclusão imediata na compra.
- **Total:** soma dos subtotais, exibida na tela. O valor gravado é calculado pela API.

Após o registro, a tela volta à aba Compras da ficha, quando aberta por ela; quando aberta pelo menu, fica em branco para a próxima compra.

### Produtos

Catálogo de referência; o Open permanece como fonte oficial de preço e estoque.

- Busca por nome, código, categoria ou marca, sem distinção de acentos. É feita no navegador, sobre a lista completa; paginação de 10 produtos por página.
- Produtos inativos ficam ocultos; o seletor "Mostrar inativos" os inclui na lista.
- Colunas: nome com código, categoria, marca, preço ("Sem preço" quando não informado) e data da última alteração do cadastro.
- Cadastro e edição na mesma janela. Nome e código são obrigatórios. Categoria e marca são de texto livre, com sugestão dos valores já utilizados. O código pode ser corrigido, desde que não pertença a outro produto.
- A desativação pede confirmação. O produto inativo deixa de aparecer no registro de compras e permanece no histórico.

## Funcionamento

### Fluxo de dados

```
Componente (ex.: ContatosDoDia)
   │  useQuery / useMutation (TanStack Query)
   ▼
Função da pasta api/ (ex.: buscarContatosDoDia)
   │  requisicao() em api/http.ts (fetch)
   ▼
Backend (ex.: GET /contatos/hoje)
```

- **Consultas** (`useQuery`): buscam dados e os guardam em cache, identificados por uma chave (ex.: `['contatos-do-dia']`). O componente recebe `data`, `isLoading` e `isError`.
- **Alterações** (`useMutation`): enviam dados (ex.: registrar a execução de um contato). Após o sucesso, a chave correspondente é invalidada e a lista é recarregada.
- **Erros**: respostas 4xx e 5xx viram `ErroApi`, com a mensagem extraída do corpo Problem Details (`detail` ou lista `erros`). A mensagem é exibida em notificação ou alerta.

### Acesso

`AcessoProvider` consulta `GET /acesso/eu` ao abrir a aplicação e exibe a entrada ou as telas. O funcionário que entrou fica disponível pelo hook `useAcesso()`; ações que registram autoria (execução de contato, compra) usam esse funcionário.

A sessão é mantida pelo backend. O navegador guarda apenas o cookie que a identifica, inacessível ao JavaScript (`HttpOnly`) e enviado nas requisições por `credentials: 'include'`. Uma resposta 401 fora de `/acesso` indica sessão encerrada: `api/http.ts` avisa o contexto, que exibe a entrada.

### WhatsApp

O botão abre `https://wa.me/55DDDNUMERO` em nova aba: apenas a conversa, sem envio automático de mensagem. Telefones com menos de 10 dígitos não exibem o botão.

## Decisões de interface

| Decisão | Motivo |
|---|---|
| Paleta: azul-céu (principal), laranja (destaques e avisos), azul-marinho (menu lateral), fundo creme | Identidade visual baseada no logotipo da loja |
| Prioridade para computador; largura mínima considerada de 1024 px | Uso principal no computador do balcão, com monitor pequeno. Adaptação para celular prevista para etapa posterior |
| Contatos em cartões, com ações à direita | Leitura rápida durante a ligação; observação e resultado no mesmo bloco |
| Produtos frequentes no cartão do contato | Apoio à conversa com o cliente |
| Entrada pela escolha do nome, sem nome de usuário | Equipe pequena e com pouca familiaridade com computadores |
| Entrada sobre a tela atual quando a sessão termina | Uma compra em digitação não é perdida |
| Ficha do cliente em abas, em vez de página única com rolagem | Monitor pequeno: cada assunto cabe na tela sem rolagem; dados de cada aba carregados só quando necessários |
| Clientes inativos ocultos por padrão | Lista do dia a dia contém apenas clientes atendidos atualmente; inativos continuam acessíveis pelo filtro |
| Vendedor preenchido com o funcionário que entrou, com possibilidade de troca | Agiliza o caso comum e permite registrar a venda feita por outra pessoa |
| Cadastro rápido de produto na própria compra | A falta de um produto no cadastro não interrompe o registro |
| Tela de compra sem envio pela tecla Enter | Leitores de código de barras enviam Enter após o código; o registro ocorre apenas pelo botão |
| Desativação em vez de exclusão | Preserva o histórico de compras e contatos |
| Sugestão de categorias e marcas já utilizadas | Reduz grafias diferentes do mesmo termo, sem impedir valores novos |
| Formulários em janelas (modais) | Cadastro e edição sem sair da tela atual |

## Mapa de conceitos

Referência entre conceitos de React/TypeScript e os arquivos onde aparecem.

| Conceito | Onde aparece |
|---|---|
| Componente e JSX | Todos os arquivos `.tsx`; exemplo simples: `componentes/BotaoWhatsApp.tsx` |
| Props (dados recebidos pelo componente) | `CartaoContato({ contato })`, `ProdutosFrequentes({ clienteId })` |
| Estado local (`useState`) | Campo de observação em `componentes/CartaoContato.tsx` |
| Renderização condicional e listas (`map`, `key`) | `paginas/ContatosDoDia.tsx` |
| Contexto (`createContext`, `useContext`) | `contexto/AcessoContexto.tsx` |
| Hook personalizado | `useAcesso()` em `contexto/AcessoContexto.tsx` |
| Requisições HTTP (`fetch`, `async`/`await`) | `api/http.ts` |
| Dados do servidor (`useQuery`, `useMutation`, cache) | `paginas/ContatosDoDia.tsx`, `componentes/CartaoContato.tsx` |
| Rotas (`Routes`, `Route`, `NavLink`) | `App.tsx` |
| Tipos e interfaces TypeScript | `api/tipos.ts` |
| Tipos genéricos (`<T>`) | `requisicao<T>()` em `api/http.ts` |
| Tema e paleta de cores | `estilos/tema.ts` |
| CSS Modules (estilos com escopo do componente) | `estilos/layout.module.css`, usado em `App.tsx` |
| Componente que recebe outro componente (ícone) como prop | `CabecalhoDaPagina`, `EmConstrucao` |
| Sessão e cookies (`credentials: 'include'`) | `api/http.ts` |
| Efeito (`useEffect`) | Registro do aviso de sessão encerrada em `contexto/AcessoContexto.tsx` |
| Variáveis de ambiente (`import.meta.env`) | `api/http.ts` |
| Parâmetros da rota (`useParams`) e navegação por código (`useNavigate`) | `paginas/FichaCliente.tsx`, `paginas/Clientes.tsx` |
| Formulário controlado (valor no estado, `onChange`, `onSubmit`) | `componentes/FormularioCliente.tsx` |
| Validação no navegador antes do envio | `componentes/FormularioCliente.tsx` (nome, telefone, CPF) |
| Debounce (esperar o fim da digitação) | `useDebouncedValue` em `paginas/Clientes.tsx` |
| Invalidação e atualização do cache após gravação | `invalidateQueries` e `setQueryData` em `FormularioCliente.tsx` e `FichaCliente.tsx` |
| Propagação de eventos (`stopPropagation`) | Botão do WhatsApp dentro da linha clicável em `paginas/Clientes.tsx` |
| Divisão de uma tela em componentes menores | `paginas/FichaCliente.tsx` e a pasta `paginas/ficha/` |
| Parâmetros de consulta na URL (`useSearchParams`) | `?cliente=` em `paginas/RegistrarCompra.tsx`; `?aba=` em `paginas/FichaCliente.tsx` |
| Lista em estado (incluir, alterar e remover sem modificar a original) | `adicionarProduto` e `alterarItem` em `paginas/RegistrarCompra.tsx` |
| Valor derivado (calculado a cada exibição, sem estado próprio) | Total e validação em `paginas/RegistrarCompra.tsx` |
| Estado no componente pai, alterado pelo filho por funções (`aoAlterar`, `aoRemover`) | `RegistrarCompra.tsx` e `TabelaItensDaCompra.tsx` |
| Recriação de componente por `key` | Formulário em branco após o registro, em `paginas/RegistrarCompra.tsx` |
| Funções puras separadas da tela | `utils/calculoCompra.ts` |
| Cálculo monetário com números inteiros (centavos) | `utils/calculoCompra.ts` |
| Componente reutilizado com variações por props opcionais | `componentes/FormularioProduto.tsx` (`produto`, `rapido`), usado em `Produtos.tsx` e `RegistrarCompra.tsx` |
| União de tipos no estado (`Produto \| 'novo' \| null`) | Janela de formulário em `paginas/Produtos.tsx` |
| Filtro no navegador (`filter`) em vez de consulta à API | `paginas/Produtos.tsx`; comparar com a busca de `paginas/Clientes.tsx` |
