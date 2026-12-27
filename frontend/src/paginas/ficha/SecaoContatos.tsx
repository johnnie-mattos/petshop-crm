import { Badge, Button, Group, Loader, Stack, Table, Text } from '@mantine/core';
import { IconCalendarPlus } from '@tabler/icons-react';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { buscarContatosDoCliente } from '../../api/clientes';
import { buscarFuncionarios } from '../../api/funcionarios';
import type { StatusContato } from '../../api/tipos';
import { FormularioAgendamento } from '../../componentes/FormularioAgendamento';
import { formatarData, formatarDataHora } from '../../utils/formatacao';

const SITUACOES: Record<StatusContato, { rotulo: string; cor: string }> = {
  pendente: { rotulo: 'Pendente', cor: 'laranja' },
  realizado: { rotulo: 'Realizado', cor: 'azul' },
  nao_atendeu: { rotulo: 'Não atendeu', cor: 'yellow' },
  cancelado: { rotulo: 'Cancelado', cor: 'gray' },
};

/** Aba "Contatos": todos os contatos do cliente e agendamento manual. */
export function SecaoContatos({ clienteId, clienteAtivo }: { clienteId: number; clienteAtivo: boolean }) {
  const [agendamentoAberto, setAgendamentoAberto] = useState(false);
  const { data: contatos, isLoading, isError } = useQuery({
    queryKey: ['contatos-cliente', clienteId],
    queryFn: () => buscarContatosDoCliente(clienteId),
  });
  const { data: funcionarios } = useQuery({ queryKey: ['funcionarios'], queryFn: buscarFuncionarios });
  const nomeDoFuncionario = (id: number | null) =>
    id === null ? '—' : (funcionarios?.find((f) => f.id === id)?.nome ?? `Funcionário ${id}`);

  return (
    <Stack gap="sm">
      <Group justify="flex-end">
        <Button
          size="xs"
          variant="light"
          leftSection={<IconCalendarPlus size={16} />}
          onClick={() => setAgendamentoAberto(true)}
          disabled={!clienteAtivo}
          title={clienteAtivo ? undefined : 'Cliente inativo'}
        >
          Agendar contato
        </Button>
      </Group>
      {isLoading && <Loader size="sm" />}
      {isError && <Text c="red">Não foi possível carregar os contatos.</Text>}
      {contatos && contatos.length === 0 && (
        <Text c="dimmed" ta="center" py="md">
          Nenhum contato registrado.
        </Text>
      )}
      {contatos && contatos.length > 0 && (
        <Table fz="sm" verticalSpacing={6}>
          <Table.Thead>
            <Table.Tr>
              <Table.Th>Data prevista</Table.Th>
              <Table.Th>Motivo</Table.Th>
              <Table.Th>Situação</Table.Th>
              <Table.Th>Realizado por</Table.Th>
              <Table.Th>Observações</Table.Th>
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {contatos.map((contato) => (
              <Table.Tr key={contato.id}>
                <Table.Td>{formatarData(contato.dataDoContato)}</Table.Td>
                <Table.Td>{contato.motivo ?? '—'}</Table.Td>
                <Table.Td>
                  <Badge variant="light" color={SITUACOES[contato.status].cor}>
                    {SITUACOES[contato.status].rotulo}
                  </Badge>
                </Table.Td>
                <Table.Td>
                  {nomeDoFuncionario(contato.funcionarioId)}
                  {contato.realizadoEm && (
                    <Text size="xs" c="dimmed">
                      {formatarDataHora(contato.realizadoEm)}
                    </Text>
                  )}
                </Table.Td>
                <Table.Td>{contato.observacoes ?? '—'}</Table.Td>
              </Table.Tr>
            ))}
          </Table.Tbody>
        </Table>
      )}
      <FormularioAgendamento
        clienteId={clienteId}
        aberto={agendamentoAberto}
        aoFechar={() => setAgendamentoAberto(false)}
      />
    </Stack>
  );
}
