import { get } from './http';
import type { Funcionario } from './tipos';

/** GET /funcionarios. */
export const buscarFuncionarios = () => get<Funcionario[]>('/funcionarios');
