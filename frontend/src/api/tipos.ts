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
