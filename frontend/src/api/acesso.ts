import { ErroApi, get, post } from './http';
import type { DadosAcesso, FuncionarioDeAcesso, FuncionarioLogado } from './tipos';

/** GET /acesso/funcionarios: nomes exibidos na tela de entrada. */
export const buscarFuncionariosDeAcesso = () => get<FuncionarioDeAcesso[]>('/acesso/funcionarios');

/** GET /acesso/eu: funcionário da sessão atual; null quando não há login. */
export async function buscarFuncionarioLogado(): Promise<FuncionarioLogado | null> {
  try {
    return await get<FuncionarioLogado>('/acesso/eu');
  } catch (erro) {
    if (erro instanceof ErroApi && erro.status === 401) {
      return null;
    }
    throw erro;
  }
}

/** POST /acesso/primeiro-acesso: cria a senha e inicia a sessão. */
export const criarSenha = (dados: DadosAcesso) => post<FuncionarioLogado>('/acesso/primeiro-acesso', dados);

/** POST /acesso/entrar. */
export const entrar = (dados: DadosAcesso) => post<FuncionarioLogado>('/acesso/entrar', dados);

/** POST /acesso/sair. */
export const sair = () => post<null>('/acesso/sair');
