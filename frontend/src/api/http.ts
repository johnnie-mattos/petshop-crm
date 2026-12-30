import type { ProblemaApi } from './tipos';

/** Endereço da API. Definido em VITE_API_URL (arquivo .env.local); padrão: backend local. */
export const API_URL: string = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

/** Erro devolvido pela API, com a mensagem pronta para exibição. */
export class ErroApi extends Error {
  readonly status: number;
  readonly problema: ProblemaApi | null;

  constructor(status: number, problema: ProblemaApi | null) {
    super(ErroApi.montarMensagem(status, problema));
    this.status = status;
    this.problema = problema;
  }

  private static montarMensagem(status: number, problema: ProblemaApi | null): string {
    if (problema?.erros?.length) {
      return problema.erros.map((erro) => erro.mensagem).join(' ');
    }
    return problema?.detail ?? problema?.title ?? `Erro ${status} ao acessar a API.`;
  }
}

let avisarSessaoEncerrada: () => void = () => {};

/** Define a função chamada quando a API recusa uma requisição por falta de login (401). */
export function aoEncerrarSessao(acao: () => void) {
  avisarSessaoEncerrada = acao;
}

/**
 * Chamada HTTP à API. Converte o corpo JSON da resposta e transforma respostas de erro
 * (status 4xx e 5xx) em ErroApi.
 */
export async function requisicao<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  let resposta: Response;
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      ...opcoes,
      credentials: 'include', // envia o cookie da sessão
      headers: { 'Content-Type': 'application/json', ...opcoes.headers },
    });
  } catch {
    throw new Error('Não foi possível conectar à API. Verifique se o backend está em execução.');
  }

  const texto = await resposta.text();
  const corpo: unknown = texto ? JSON.parse(texto) : null;

  if (!resposta.ok) {
    // Em /acesso, 401 significa senha incorreta ou ausência de login, não sessão encerrada.
    if (resposta.status === 401 && !caminho.startsWith('/acesso')) {
      avisarSessaoEncerrada();
    }
    throw new ErroApi(resposta.status, corpo as ProblemaApi | null);
  }
  return corpo as T;
}

export const get = <T>(caminho: string) => requisicao<T>(caminho);

export const post = <T>(caminho: string, dados?: unknown) =>
  requisicao<T>(caminho, {
    method: 'POST',
    body: dados === undefined ? undefined : JSON.stringify(dados),
  });

export const put = <T>(caminho: string, dados: unknown) =>
  requisicao<T>(caminho, { method: 'PUT', body: JSON.stringify(dados) });

export const patch = <T>(caminho: string, dados: unknown) =>
  requisicao<T>(caminho, { method: 'PATCH', body: JSON.stringify(dados) });
