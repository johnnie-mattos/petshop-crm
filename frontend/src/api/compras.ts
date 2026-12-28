import { post } from './http';
import type { Compra, DadosCompra } from './tipos';

/** POST /compras: registra uma compra com seus itens. */
export const registrarCompra = (dados: DadosCompra) => post<Compra>('/compras', dados);
