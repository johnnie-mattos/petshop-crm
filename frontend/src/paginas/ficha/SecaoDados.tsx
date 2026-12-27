import { Card, SimpleGrid, Stack, Text } from '@mantine/core';
import type { Cliente } from '../../api/tipos';
import { ProdutosFrequentes } from '../../componentes/ProdutosFrequentes';
import { formatarCpf, formatarDataDeInstante } from '../../utils/formatacao';

function Campo({ rotulo, valor }: { rotulo: string; valor: string | null }) {
  return (
    <Stack gap={2}>
      <Text size="xs" c="dimmed" fw={600} tt="uppercase">
        {rotulo}
      </Text>
      <Text size="sm" c={valor ? undefined : 'dimmed'}>
        {valor ?? 'Não informado'}
      </Text>
    </Stack>
  );
}

/** Aba "Dados": cadastro do cliente e produtos que costuma levar. */
export function SecaoDados({ cliente }: { cliente: Cliente }) {
  return (
    <Stack gap="md">
      <Card withBorder radius="md">
        <SimpleGrid cols={3} spacing="lg" verticalSpacing="md">
          <Campo rotulo="Telefone" valor={cliente.telefone} />
          <Campo rotulo="CPF" valor={cliente.cpf ? formatarCpf(cliente.cpf) : null} />
          <Campo rotulo="Cliente desde" valor={formatarDataDeInstante(cliente.dataDeCadastro)} />
          <Campo rotulo="Endereço" valor={cliente.endereco} />
        </SimpleGrid>
        {cliente.observacoes && (
          <Stack gap={2} mt="md">
            <Text size="xs" c="dimmed" fw={600} tt="uppercase">
              Observações
            </Text>
            <Text size="sm" style={{ whiteSpace: 'pre-line' }}>
              {cliente.observacoes}
            </Text>
          </Stack>
        )}
      </Card>
      <Card withBorder radius="md">
        <Text size="xs" c="dimmed" fw={600} tt="uppercase" mb={6}>
          Costuma levar
        </Text>
        <ProdutosFrequentes clienteId={cliente.id} />
      </Card>
    </Stack>
  );
}
