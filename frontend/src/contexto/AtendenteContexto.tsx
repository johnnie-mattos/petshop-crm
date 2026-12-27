import { createContext, useContext, useState, type ReactNode } from 'react';

const CHAVE_ARMAZENAMENTO = 'petshop-crm.atendenteId';

interface AtendenteContextoValor {
  /** Funcionário que está usando o sistema; null enquanto nenhum for selecionado. */
  atendenteId: number | null;
  definirAtendente: (id: number | null) => void;
}

const AtendenteContexto = createContext<AtendenteContextoValor | null>(null);

function lerAtendenteSalvo(): number | null {
  try {
    const valor = localStorage.getItem(CHAVE_ARMAZENAMENTO);
    return valor ? Number(valor) : null;
  } catch {
    return null;
  }
}

/**
 * Guarda o atendente selecionado no topo da tela e o mantém no navegador (localStorage)
 * entre acessos. Substituto provisório do usuário logado, até a implementação do login.
 */
export function AtendenteProvider({ children }: { children: ReactNode }) {
  const [atendenteId, setAtendenteId] = useState<number | null>(lerAtendenteSalvo);

  function definirAtendente(id: number | null) {
    setAtendenteId(id);
    try {
      if (id === null) {
        localStorage.removeItem(CHAVE_ARMAZENAMENTO);
      } else {
        localStorage.setItem(CHAVE_ARMAZENAMENTO, String(id));
      }
    } catch {
      // Armazenamento indisponível: a escolha vale apenas até fechar a página.
    }
  }

  return (
    <AtendenteContexto.Provider value={{ atendenteId, definirAtendente }}>
      {children}
    </AtendenteContexto.Provider>
  );
}

export function useAtendente(): AtendenteContextoValor {
  const contexto = useContext(AtendenteContexto);
  if (!contexto) {
    throw new Error('useAtendente deve ser usado dentro de AtendenteProvider.');
  }
  return contexto;
}
