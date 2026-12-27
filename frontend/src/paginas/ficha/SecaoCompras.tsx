import { Accordion, Badge, Group, Loader, Stack, Table, Text } from '@mantine/core';
import { useQuery } from '@tanstack/react-query';
import { buscarComprasDoCliente } from '../../api/clientes';
import { buscarFuncionarios } from '../../api/funcionarios';
import { formatarDataHora, formatarMoeda } from '../../utils/formatacao';

/** Valor em reais ou traço quando a compra foi registrada sem valor. */
const moedaOuTraco = (valor: number | null) => (valor === null ? '—' : formatarMoeda(valor));

/** Aba "Compras": histórico de compras, da mais recente para a mais antiga, com os itens. */
export function SecaoCompras({ clienteId }: { clienteId: number }) {
  const { data: compras, isLoading, isError } = useQuery({
    queryKey: ['compras', clienteId],
    queryFn: () => buscarComprasDoCliente(clienteId),
  });
  // Lista de funcionários já usada pelo seletor de atendente: o cache evita nova requisição.
  const { data: funcionarios } = useQuery({ queryKey: ['funcionarios'], queryFn: buscarFuncionarios });
  const nomeDoVendedor = (id: number) => funcionarios?.find((f) => f.id === id)?.nome ?? `Funcionário ${id}`;

  if (isLoading) {
    return <Loader size="sm" />;
  }
  if (isError) {
    return <Text c="red">Não foi possível carregar as compras.</Text>;
  }
  if (!compras?.length) {
    return (
      <Text c="dimmed" ta="center" py="md">
        Nenhuma compra registrada.
      </Text>
    );
  }

  return (
    <Accordion variant="separated" radius="md">
      {compras.map((compra) => (
        <Accordion.Item key={compra.id} value={String(compra.id)}>
          <Accordion.Control>
            <Group justify="space-between" pr="sm" wrap="nowrap">
              <Stack gap={0}>
                <Text fw={600} size="sm">
                  {formatarDataHora(compra.dataDaCompra)}
                </Text>
                <Text size="xs" c="dimmed">
                  Vendedor: {nomeDoVendedor(compra.funcionarioId)}
                  {compra.formaDePagamento && ` · ${compra.formaDePagamento}`}
                </Text>
              </Stack>
              <Group gap="xs" wrap="nowrap">
                <Badge variant="light" color="marinho">
                  {compra.itens.length} {compra.itens.length === 1 ? 'item' : 'itens'}
                </Badge>
                <Text fw={700} c="marinho.8" miw={90} ta="right">
                  {moedaOuTraco(compra.valorTotal)}
                </Text>
              </Group>
            </Group>
          </Accordion.Control>
          <Accordion.Panel>
            <Table fz="sm" verticalSpacing={4}>
              <Table.Thead>
                <Table.Tr>
                  <Table.Th>Produto</Table.Th>
                  <Table.Th ta="right">Qtd.</Table.Th>
                  <Table.Th ta="right">Valor unit.</Table.Th>
                  <Table.Th ta="right">Desconto</Table.Th>
                  <Table.Th ta="right">Subtotal</Table.Th>
                </Table.Tr>
              </Table.Thead>
              <Table.Tbody>
                {compra.itens.map((item) => (
                  <Table.Tr key={item.id}>
                    <Table.Td>{item.produtoNome}</Table.Td>
                    <Table.Td ta="right">{item.quantidade.toLocaleString('pt-BR')}</Table.Td>
                    <Table.Td ta="right">{moedaOuTraco(item.valorUnitario)}</Table.Td>
                    <Table.Td ta="right">{item.desconto > 0 ? formatarMoeda(item.desconto) : '—'}</Table.Td>
                    <Table.Td ta="right">{moedaOuTraco(item.subtotal)}</Table.Td>
                  </Table.Tr>
                ))}
              </Table.Tbody>
            </Table>
          </Accordion.Panel>
        </Accordion.Item>
      ))}
    </Accordion>
  );
}
