import { Loader, Select, Text } from '@mantine/core';
import { useDebouncedValue } from '@mantine/hooks';
import { IconSearch } from '@tabler/icons-react';
import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { buscarClientes } from '../api/clientes';

const MAXIMO_DE_OPCOES = 20;

/** Dados mínimos do cliente escolhido (atendidos por Cliente e por ClienteResumo). */
export interface ClienteEscolhido {
  id: number;
  nome: string;
  telefone: string;
}

interface Props {
  cliente: ClienteEscolhido | null;
  aoEscolher: (cliente: ClienteEscolhido | null) => void;
  erro?: string | false;
}

/** Campo de busca e escolha de cliente. A busca (nome, telefone, CPF ou nome do pet) é feita pela API. */
export function SeletorCliente({ cliente, aoEscolher, erro }: Props) {
  const [texto, setTexto] = useState(cliente?.nome ?? '');
  // Com um cliente escolhido, o campo mostra o nome dele: não é um termo de busca.
  const termo = cliente && texto === cliente.nome ? '' : texto;
  const [termoAtrasado] = useDebouncedValue(termo, 300);

  const { data: encontrados = [], isFetching, isError } = useQuery({
    queryKey: ['clientes', termoAtrasado, false],
    queryFn: () => buscarClientes(termoAtrasado, false),
    placeholderData: keepPreviousData,
  });

  const visiveis = encontrados.slice(0, MAXIMO_DE_OPCOES);
  // O escolhido precisa constar em data para o campo exibir o nome, mesmo fora do resultado da busca.
  const opcoes: ClienteEscolhido[] =
    cliente && !visiveis.some((c) => c.id === cliente.id) ? [cliente, ...visiveis] : visiveis;

  return (
    <Select
      label="Cliente"
      withAsterisk
      placeholder="Nome, telefone, CPF ou nome do pet"
      leftSection={isFetching ? <Loader size={14} /> : <IconSearch size={16} />}
      data={opcoes.map((c) => ({ value: String(c.id), label: c.nome }))}
      value={cliente ? String(cliente.id) : null}
      onChange={(valor) => aoEscolher(opcoes.find((c) => String(c.id) === valor) ?? null)}
      searchable
      searchValue={texto}
      onSearchChange={setTexto}
      // A API já filtrou: o componente só esconde o escolhido quando ele não faz parte do resultado.
      filter={({ options }) =>
        options.filter((opcao) => 'value' in opcao && visiveis.some((c) => String(c.id) === opcao.value))
      }
      renderOption={({ option }) => (
        <div>
          <Text size="sm">{option.label}</Text>
          <Text size="xs" opacity={0.75}>
            {opcoes.find((c) => String(c.id) === option.value)?.telefone}
          </Text>
        </div>
      )}
      nothingFoundMessage={isError ? 'Não foi possível buscar os clientes' : 'Nenhum cliente encontrado'}
      clearable
      error={erro}
    />
  );
}
