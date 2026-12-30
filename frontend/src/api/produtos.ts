import { get, patch, post, put } from './http';
import type { DadosProduto, Produto } from './tipos';

/** GET /produtos: ativos e inativos, em ordem alfabética. */
export const buscarProdutos = () => get<Produto[]>('/produtos');

/** POST /produtos. */
export const cadastrarProduto = (dados: DadosProduto) => post<Produto>('/produtos', dados);

/** PUT /produtos/{id}. */
export const atualizarProduto = (id: number, dados: DadosProduto) => put<Produto>(`/produtos/${id}`, dados);

/** PATCH /produtos/{id}/situacao: desativa ou reativa. */
export const alterarSituacaoProduto = (id: number, ativo: boolean) =>
  patch<Produto>(`/produtos/${id}/situacao`, { ativo });
