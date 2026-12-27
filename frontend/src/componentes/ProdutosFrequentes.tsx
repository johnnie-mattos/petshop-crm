import { Badge, Group, Loader, Text, Tooltip } from '@mantine/core';
import { useQuery } from '@tanstack/react-query';
import { buscarProdutosFrequentes } from '../api/clientes';
import { formatarDataDeInstante } from '../utils/formatacao';

/** Produtos que o cliente mais compra (até 3), com a data da última compra de cada um. */
export function ProdutosFrequentes({ clienteId }: { clienteId: number }) {
  const { data: produtos, isLoading, isError } = useQuery({
    queryKey: ['produtos-frequentes', clienteId],
    queryFn: () => buscarProdutosFrequentes(clienteId),
  });

  if (isLoading) {
    return <Loader size="xs" />;
  }
  if (isError) {
    return <Text size="xs" c="dimmed">Não foi possível carregar os produtos.</Text>;
  }
  if (!produtos?.length) {
    return <Text size="xs" c="dimmed">Sem compras registradas.</Text>;
  }

  return (
    <Group gap={6}>
      {produtos.map((produto) => (
        <Tooltip
          key={produto.produtoId}
          label={`Comprado ${produto.vezesComprado}x · última vez em ${formatarDataDeInstante(produto.ultimaCompra)}`}
        >
          <Badge variant="light" color="azul" radius="sm" tt="none" fw={600}>
            {produto.nome}
          </Badge>
        </Tooltip>
      ))}
    </Group>
  );
}
