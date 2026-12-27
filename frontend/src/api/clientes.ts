import { get, patch, post, put } from './http';
import type {
  Cliente,
  ClienteResumo,
  Compra,
  Contato,
  DadosAgendamento,
  DadosCliente,
  DadosPet,
  Pet,
  ProdutoFrequente,
} from './tipos';

/** GET /clientes?busca=&incluirInativos=: lista ou busca clientes. */
export function buscarClientes(busca: string, incluirInativos: boolean) {
  const parametros = new URLSearchParams();
  if (busca.trim()) {
    parametros.set('busca', busca.trim());
  }
  if (incluirInativos) {
    parametros.set('incluirInativos', 'true');
  }
  const consulta = parametros.toString();
  return get<ClienteResumo[]>(`/clientes${consulta ? `?${consulta}` : ''}`);
}

/** GET /clientes/{id}. */
export const buscarCliente = (id: number) => get<Cliente>(`/clientes/${id}`);

/** POST /clientes. */
export const cadastrarCliente = (dados: DadosCliente) => post<Cliente>('/clientes', dados);

/** PUT /clientes/{id}. */
export const atualizarCliente = (id: number, dados: DadosCliente) => put<Cliente>(`/clientes/${id}`, dados);

/** PATCH /clientes/{id}/situacao: desativa ou reativa. */
export const alterarSituacaoCliente = (id: number, ativo: boolean) =>
  patch<Cliente>(`/clientes/${id}/situacao`, { ativo });

/** GET /clientes/{id}/pets. */
export const buscarPetsDoCliente = (clienteId: number) => get<Pet[]>(`/clientes/${clienteId}/pets`);

/** POST /clientes/{id}/pets. */
export const cadastrarPet = (clienteId: number, dados: DadosPet) =>
  post<Pet>(`/clientes/${clienteId}/pets`, dados);

/** GET /clientes/{id}/compras: histórico, da mais recente para a mais antiga. */
export const buscarComprasDoCliente = (clienteId: number) => get<Compra[]>(`/clientes/${clienteId}/compras`);

/** GET /clientes/{id}/contatos: todos os contatos do cliente. */
export const buscarContatosDoCliente = (clienteId: number) => get<Contato[]>(`/clientes/${clienteId}/contatos`);

/** POST /clientes/{id}/contatos: agenda um contato manualmente. */
export const agendarContato = (clienteId: number, dados: DadosAgendamento) =>
  post<Contato>(`/clientes/${clienteId}/contatos`, dados);

/** GET /clientes/{id}/produtos-frequentes: produtos que o cliente costuma levar. */
export const buscarProdutosFrequentes = (clienteId: number, limite = 3) =>
  get<ProdutoFrequente[]>(`/clientes/${clienteId}/produtos-frequentes?limite=${limite}`);
