import { get } from './http';
import type { ProdutoFrequente } from './tipos';

/** GET /clientes/{id}/produtos-frequentes: produtos que o cliente costuma levar. */
export const buscarProdutosFrequentes = (clienteId: number, limite = 3) =>
  get<ProdutoFrequente[]>(`/clientes/${clienteId}/produtos-frequentes?limite=${limite}`);
