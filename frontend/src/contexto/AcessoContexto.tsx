import { Button, Center, Loader, Modal, Stack, Text } from '@mantine/core';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { buscarFuncionarioLogado, sair as encerrarSessao } from '../api/acesso';
import { aoEncerrarSessao } from '../api/http';
import type { FuncionarioLogado } from '../api/tipos';
import { Entrar } from '../paginas/Entrar';

interface AcessoContextoValor {
  /** Funcionário que entrou no sistema. */
  funcionario: FuncionarioLogado;
  sair: () => Promise<void>;
}

const AcessoContexto = createContext<AcessoContextoValor | null>(null);

/**
 * Exibe a aplicação somente após o login e informa às telas quem entrou.
 * Se a sessão terminar durante o uso, a entrada aparece sobre a tela atual,
 * preservando o que estava sendo digitado.
 */
export function AcessoProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [sessaoEncerrada, setSessaoEncerrada] = useState(false);
  const { data: funcionario, isLoading, isError, error, refetch } = useQuery({
    queryKey: ['acesso'],
    queryFn: buscarFuncionarioLogado,
    staleTime: Infinity,
    retry: false,
  });

  useEffect(() => aoEncerrarSessao(() => setSessaoEncerrada(true)), []);

  function aoEntrar(logado: FuncionarioLogado) {
    queryClient.setQueryData(['acesso'], logado);
    setSessaoEncerrada(false);
    // Recarrega o que falhou por falta de login.
    queryClient.invalidateQueries({ predicate: (consulta) => consulta.queryKey[0] !== 'acesso' });
  }

  async function sair() {
    await encerrarSessao();
    // Descarta os dados em cache: o próximo funcionário começa sem nada do anterior.
    queryClient.removeQueries({ predicate: (consulta) => consulta.queryKey[0] !== 'acesso' });
    queryClient.setQueryData(['acesso'], null);
  }

  if (isLoading) {
    return (
      <Center h="100vh">
        <Loader />
      </Center>
    );
  }
  if (isError) {
    return (
      <Center h="100vh">
        <Stack align="center">
          <Text c="red">{error.message}</Text>
          <Button onClick={() => refetch()}>Tentar novamente</Button>
        </Stack>
      </Center>
    );
  }
  if (!funcionario) {
    return <Entrar aoEntrar={aoEntrar} />;
  }

  return (
    <AcessoContexto.Provider value={{ funcionario, sair }}>
      {children}
      <Modal
        opened={sessaoEncerrada}
        onClose={() => {}}
        fullScreen
        withCloseButton={false}
        closeOnEscape={false}
        zIndex={1000}
        padding={0}
        aria-label="Entrar novamente"
      >
        <Entrar aoEntrar={aoEntrar} aviso="Sua sessão terminou. Entre de novo para continuar de onde parou." />
      </Modal>
    </AcessoContexto.Provider>
  );
}

export function useAcesso(): AcessoContextoValor {
  const contexto = useContext(AcessoContexto);
  if (!contexto) {
    throw new Error('useAcesso deve ser usado dentro de AcessoProvider.');
  }
  return contexto;
}
