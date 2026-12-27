import { Select } from '@mantine/core';
import { IconUser } from '@tabler/icons-react';
import { useQuery } from '@tanstack/react-query';
import { buscarFuncionarios } from '../api/funcionarios';
import { useAtendente } from '../contexto/AtendenteContexto';

/**
 * Seleção do funcionário que está usando o sistema (topo da tela).
 * Lista apenas funcionários ativos. Provisório até a implementação do login.
 */
export function SeletorAtendente() {
  const { atendenteId, definirAtendente } = useAtendente();
  const { data: funcionarios = [], isLoading } = useQuery({
    queryKey: ['funcionarios'],
    queryFn: buscarFuncionarios,
  });

  const opcoes = funcionarios
    .filter((funcionario) => funcionario.ativo)
    .map((funcionario) => ({ value: String(funcionario.id), label: funcionario.nome }));

  return (
    <Select
      aria-label="Atendente"
      placeholder={isLoading ? 'Carregando...' : 'Selecione o atendente'}
      leftSection={<IconUser size={16} />}
      data={opcoes}
      value={atendenteId === null ? null : String(atendenteId)}
      onChange={(valor) => definirAtendente(valor === null ? null : Number(valor))}
      w={240}
      size="sm"
      allowDeselect={false}
      searchable
      nothingFoundMessage="Nenhum funcionário ativo"
    />
  );
}
