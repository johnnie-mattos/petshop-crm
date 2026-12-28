import { ActionIcon, NumberInput, Table, Text } from '@mantine/core';
import { IconTrash } from '@tabler/icons-react';
import { errosDoItem, subtotalDoItem, type ItemEmEdicao } from '../utils/calculoCompra';
import { formatarMoeda } from '../utils/formatacao';

interface Props {
  itens: ItemEmEdicao[];
  /** Exibe as mensagens de validação dos campos. */
  mostrarErros: boolean;
  aoAlterar: (produtoId: number, alteracao: Partial<ItemEmEdicao>) => void;
  aoRemover: (produtoId: number) => void;
}

/** Configuração comum dos campos de valor em reais. */
const CAMPO_MOEDA = {
  decimalSeparator: ',',
  thousandSeparator: '.',
  decimalScale: 2,
  min: 0,
  max: 99999999.99,
  allowNegative: false,
  hideControls: true,
  size: 'sm',
} as const;

/** Itens da compra em edição: quantidade, valor unitário e desconto alteráveis, com subtotal. */
export function TabelaItensDaCompra({ itens, mostrarErros, aoAlterar, aoRemover }: Props) {
  return (
    <Table verticalSpacing="xs" horizontalSpacing="xs" layout="fixed">
      <Table.Thead>
        <Table.Tr>
          <Table.Th>Produto</Table.Th>
          <Table.Th w={90}>Qtd.</Table.Th>
          <Table.Th w={125}>Valor unit. (R$)</Table.Th>
          <Table.Th w={125}>Desconto (R$)</Table.Th>
          <Table.Th w={110} ta="right">
            Subtotal
          </Table.Th>
          <Table.Th w={44} />
        </Table.Tr>
      </Table.Thead>
      <Table.Tbody>
        {itens.map((item) => {
          const { produto } = item;
          const erros = errosDoItem(item);
          const subtotal = subtotalDoItem(item);
          return (
            <Table.Tr key={produto.id}>
              <Table.Td>
                <Text size="sm" fw={600}>
                  {produto.nome}
                </Text>
                <Text size="xs" c="dimmed">
                  Cód. {produto.codigo}
                </Text>
              </Table.Td>
              <Table.Td>
                <NumberInput
                  aria-label={`Quantidade de ${produto.nome}`}
                  decimalSeparator=","
                  decimalScale={3}
                  min={0}
                  max={9999999}
                  allowNegative={false}
                  hideControls
                  size="sm"
                  value={item.quantidade}
                  onChange={(quantidade) => aoAlterar(produto.id, { quantidade })}
                  error={mostrarErros && erros.quantidade}
                />
              </Table.Td>
              <Table.Td>
                <NumberInput
                  {...CAMPO_MOEDA}
                  aria-label={`Valor unitário de ${produto.nome}`}
                  placeholder={produto.preco === null ? 'Sem preço' : produto.preco.toFixed(2).replace('.', ',')}
                  fixedDecimalScale
                  value={item.valorUnitario}
                  onChange={(valorUnitario) => aoAlterar(produto.id, { valorUnitario })}
                  error={mostrarErros && erros.valorUnitario}
                />
              </Table.Td>
              <Table.Td>
                <NumberInput
                  {...CAMPO_MOEDA}
                  aria-label={`Desconto de ${produto.nome}`}
                  placeholder="0,00"
                  fixedDecimalScale
                  value={item.desconto}
                  onChange={(desconto) => aoAlterar(produto.id, { desconto })}
                  error={mostrarErros && erros.desconto}
                />
              </Table.Td>
              <Table.Td ta="right">
                <Text size="sm" fw={600}>
                  {subtotal === null ? '—' : formatarMoeda(subtotal)}
                </Text>
              </Table.Td>
              <Table.Td>
                <ActionIcon
                  variant="subtle"
                  color="red"
                  aria-label={`Remover ${produto.nome}`}
                  onClick={() => aoRemover(produto.id)}
                >
                  <IconTrash size={18} />
                </ActionIcon>
              </Table.Td>
            </Table.Tr>
          );
        })}
      </Table.Tbody>
    </Table>
  );
}
