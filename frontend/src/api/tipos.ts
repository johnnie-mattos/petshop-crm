// Tipos dos dados trocados com a API. Espelham os records do backend
// (ex.: ContatoResponse.java). Datas chegam como texto no formato ISO 8601.

export type StatusContato = 'pendente' | 'realizado' | 'nao_atendeu' | 'cancelado';

export interface Funcionario {
  id: number;
  nome: string;
  cargo: string | null;
  ativo: boolean;
}

export interface Contato {
  id: number;
  clienteId: number;
  clienteNome: string;
  clienteTelefone: string;
  funcionarioId: number | null;
  dataDoContato: string; // AAAA-MM-DD
  realizadoEm: string | null;
  motivo: string | null;
  status: StatusContato;
  observacoes: string | null;
}

export interface ExecucaoContato {
  funcionarioId: number;
  resultado: Exclude<StatusContato, 'pendente'>;
  observacoes: string | null;
}

export interface GeracaoDeContatos {
  contatosCriados: number;
}

export interface ProdutoFrequente {
  produtoId: number;
  nome: string;
  vezesComprado: number;
  ultimaCompra: string;
}

/** Corpo das respostas de erro da API (RFC 9457, Problem Details). */
export interface ProblemaApi {
  title?: string;
  status?: number;
  detail?: string;
  erros?: { campo: string; mensagem: string }[];
}

export interface ClienteResumo {
  id: number;
  nome: string;
  telefone: string;
  cpf: string | null;
  ativo: boolean;
  ultimaCompra: string | null;
}

export interface Cliente {
  id: number;
  nome: string;
  telefone: string;
  cpf: string | null;
  endereco: string | null;
  observacoes: string | null;
  dataDeCadastro: string;
  ativo: boolean;
}

/** Corpo de cadastro e alteração de cliente. */
export interface DadosCliente {
  nome: string;
  telefone: string;
  cpf: string | null;
  endereco: string | null;
  observacoes: string | null;
}

export interface Pet {
  id: number;
  clienteId: number;
  nome: string | null;
  especie: string | null;
  raca: string | null;
  porte: string | null;
  dataDeNascimento: string | null; // AAAA-MM-DD
  observacoes: string | null;
  ativo: boolean;
}

export type DadosPet = Omit<Pet, 'id' | 'clienteId' | 'ativo'>;

export interface ItemDaCompra {
  id: number;
  produtoId: number;
  produtoNome: string;
  quantidade: number;
  valorUnitario: number | null; // opcional: dados importados podem não ter preço
  desconto: number;
  subtotal: number | null;
}

export interface Compra {
  id: number;
  clienteId: number;
  funcionarioId: number;
  dataDaCompra: string;
  valorTotal: number | null;
  formaDePagamento: string | null;
  codigoExterno: string | null;
  atualizadoEm: string;
  itens: ItemDaCompra[];
}

export interface DadosAgendamento {
  dataDoContato: string | null;
  motivo: string | null;
  observacoes: string | null;
}

export interface Produto {
  id: number;
  nome: string;
  codigo: string;
  categoria: string | null;
  marca: string | null;
  preco: number | null;
  ativo: boolean;
  atualizadoEm: string;
}

/** Corpo de cadastro e alteração de produto de referência. */
export interface DadosProduto {
  nome: string;
  codigo: string;
  categoria: string | null;
  marca: string | null;
  preco: number | null;
}

/** Corpo do registro de compra. Sem valorTotal: a API calcula a soma dos itens. */
export interface DadosCompra {
  clienteId: number;
  funcionarioId: number;
  dataDaCompra: string | null; // instante ISO 8601; null = instante do registro
  formaDePagamento: string | null;
  codigoExterno: string | null;
  itens: DadosItemDaCompra[];
}

export interface DadosItemDaCompra {
  produtoId: number;
  quantidade: number;
  valorUnitario: number | null; // null = preço de referência do produto
  desconto: number | null;
}

/** Funcionário na tela de entrada; temSenha false indica primeiro acesso. */
export interface FuncionarioDeAcesso {
  id: number;
  nome: string;
  temSenha: boolean;
}

export interface FuncionarioLogado {
  id: number;
  nome: string;
}

export interface DadosAcesso {
  funcionarioId: number;
  senha: string;
}
