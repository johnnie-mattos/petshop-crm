import { get, post } from './http';
import type { DadosProduto, Produto } from './tipos';

/** GET /produtos. */
export const buscarProdutos = () => get<Produto[]>('/produtos');

/** POST /produtos. */
export const cadastrarProduto = (dados: DadosProduto) => post<Produto>('/produtos', dados);
