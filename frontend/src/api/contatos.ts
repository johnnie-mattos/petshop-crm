import { get, post } from './http';
import type { Contato, ExecucaoContato, GeracaoDeContatos } from './tipos';

/** GET /contatos/hoje: pendentes de hoje e dos dias anteriores. */
export const buscarContatosDoDia = () => get<Contato[]>('/contatos/hoje');

/** POST /contatos/geracao: executa a geração automática. */
export const gerarContatos = () => post<GeracaoDeContatos>('/contatos/geracao');

/** POST /contatos/{id}/execucao: registra o resultado de um contato. */
export const registrarExecucao = (contatoId: number, dados: ExecucaoContato) =>
  post<Contato>(`/contatos/${contatoId}/execucao`, dados);
