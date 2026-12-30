import {
  ActionIcon,
  Badge,
  Button,
  Card,
  Center,
  Group,
  Loader,
  Modal,
  Pagination,
  Stack,
  Switch,
  Table,
  Text,
  TextInput,
  Tooltip,
} from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { IconBox, IconBoxOff, IconPencil, IconPlus, IconRestore, IconSearch } from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { alterarSituacaoProduto, buscarProdutos } from '../api/produtos';
import type { Produto } from '../api/tipos';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { FormularioProduto } from '../componentes/FormularioProduto';
import { formatarDataDeInstante, formatarMoeda, normalizarBusca } from '../utils/formatacao';

const POR_PAGINA = 10;

/** Indica se o termo (já normalizado) aparece no nome, código, categoria ou marca do produto. */
function correspondeABusca(produto: Produto, termo: string): boolean {
  return [produto.nome, produto.codigo, produto.categoria, produto.marca].some(
    (campo) => campo !== null && normalizarBusca(campo).includes(termo),
  );
}

/** Lista e busca de produtos de referência, com cadastro, edição e desativação. */
export function Produtos() {
  const queryClient = useQueryClient();
  const [busca, setBusca] = useState('');
  const [incluirInativos, setIncluirInativos] = useState(false);
  const [pagina, setPagina] = useState(1);
  // Janela de formulário: fechada (null), cadastro ('novo') ou edição do produto indicado.
  const [formulario, setFormulario] = useState<Produto | 'novo' | null>(null);
  const [aDesativar, setADesativar] = useState<Produto | null>(null);

  const { data: produtos, isLoading, isError, error } = useQuery({
    queryKey: ['produtos'],
    queryFn: buscarProdutos,
  });

  const situacao = useMutation({
    mutationFn: ({ id, ativo }: { id: number; ativo: boolean }) => alterarSituacaoProduto(id, ativo),
    onSuccess: (produto) => {
      queryClient.invalidateQueries({ queryKey: ['produtos'] });
      notifications.show({
        color: 'azul',
        message: `Produto ${produto.nome} ${produto.ativo ? 'reativado' : 'desativado'}.`,
      });
      setADesativar(null);
    },
    onError: (erro) => notifications.show({ color: 'red', message: erro.message }),
  });

  const termo = normalizarBusca(busca);
  const encontrados = (produtos ?? []).filter(
    (produto) => (incluirInativos || produto.ativo) && correspondeABusca(produto, termo),
  );
  const total = encontrados.length;
  const totalDePaginas = Math.max(1, Math.ceil(total / POR_PAGINA));
  const paginaAtual = Math.min(pagina, totalDePaginas);
  const visiveis = encontrados.slice((paginaAtual - 1) * POR_PAGINA, paginaAtual * POR_PAGINA);

  return (
    <>
      <CabecalhoDaPagina
        titulo="Produtos"
        icone={<IconBox size={22} />}
        complemento={
          <Badge variant="light" color="marinho" size="lg">
            {total}
          </Badge>
        }
        acoes={
          <Button leftSection={<IconPlus size={18} />} color="laranja" onClick={() => setFormulario('novo')}>
            Novo produto
          </Button>
        }
      />

      <Card withBorder radius="md" p="md">
        <Group mb="md" align="center">
          <TextInput
            flex={1}
            placeholder="Buscar por nome, código, categoria ou marca"
            leftSection={<IconSearch size={16} />}
            value={busca}
            onChange={(e) => {
              setBusca(e.currentTarget.value);
              setPagina(1);
            }}
            aria-label="Buscar produtos"
          />
          <Switch
            label="Mostrar inativos"
            checked={incluirInativos}
            onChange={(e) => {
              setIncluirInativos(e.currentTarget.checked);
              setPagina(1);
            }}
          />
        </Group>

        {isLoading && (
          <Center py="xl">
            <Loader />
          </Center>
        )}
        {isError && (
          <Text c="red" py="md">
            Não foi possível carregar os produtos: {error.message}
          </Text>
        )}
        {produtos && total === 0 && (
          <Text c="dimmed" ta="center" py="xl">
            {produtos.length === 0 ? 'Nenhum produto cadastrado.' : 'Nenhum produto encontrado.'}
          </Text>
        )}

        {total > 0 && (
          <Stack gap="sm">
            <Table highlightOnHover verticalSpacing="xs">
              <Table.Thead>
                <Table.Tr>
                  <Table.Th>Produto</Table.Th>
                  <Table.Th>Categoria</Table.Th>
                  <Table.Th>Marca</Table.Th>
                  <Table.Th ta="right">Preço</Table.Th>
                  <Table.Th>Atualizado em</Table.Th>
                  <Table.Th w={84} />
                </Table.Tr>
              </Table.Thead>
              <Table.Tbody>
                {visiveis.map((produto) => (
                  <Table.Tr key={produto.id}>
                    <Table.Td>
                      <Group gap="xs">
                        <Text size="sm" fw={600} c={produto.ativo ? 'marinho.8' : 'dimmed'}>
                          {produto.nome}
                        </Text>
                        {!produto.ativo && (
                          <Badge variant="light" color="gray" size="sm">
                            Inativo
                          </Badge>
                        )}
                      </Group>
                      <Text size="xs" c="dimmed">
                        Cód. {produto.codigo}
                      </Text>
                    </Table.Td>
                    <Table.Td>{produto.categoria ?? '—'}</Table.Td>
                    <Table.Td>{produto.marca ?? '—'}</Table.Td>
                    <Table.Td ta="right" style={{ whiteSpace: 'nowrap' }}>
                      {produto.preco === null ? (
                        <Text size="sm" c="dimmed">
                          Sem preço
                        </Text>
                      ) : (
                        formatarMoeda(produto.preco)
                      )}
                    </Table.Td>
                    <Table.Td>{formatarDataDeInstante(produto.atualizadoEm)}</Table.Td>
                    <Table.Td>
                      <Group gap={4} wrap="nowrap" justify="flex-end">
                        <Tooltip label="Editar">
                          <ActionIcon
                            variant="subtle"
                            aria-label={`Editar ${produto.nome}`}
                            onClick={() => setFormulario(produto)}
                          >
                            <IconPencil size={18} />
                          </ActionIcon>
                        </Tooltip>
                        {produto.ativo ? (
                          <Tooltip label="Desativar">
                            <ActionIcon
                              variant="subtle"
                              color="red"
                              aria-label={`Desativar ${produto.nome}`}
                              onClick={() => setADesativar(produto)}
                            >
                              <IconBoxOff size={18} />
                            </ActionIcon>
                          </Tooltip>
                        ) : (
                          <Tooltip label="Reativar">
                            <ActionIcon
                              variant="subtle"
                              aria-label={`Reativar ${produto.nome}`}
                              loading={situacao.isPending && situacao.variables.id === produto.id}
                              onClick={() => situacao.mutate({ id: produto.id, ativo: true })}
                            >
                              <IconRestore size={18} />
                            </ActionIcon>
                          </Tooltip>
                        )}
                      </Group>
                    </Table.Td>
                  </Table.Tr>
                ))}
              </Table.Tbody>
            </Table>
            {totalDePaginas > 1 && (
              <Group justify="center">
                <Pagination total={totalDePaginas} value={paginaAtual} onChange={setPagina} size="sm" />
              </Group>
            )}
          </Stack>
        )}
      </Card>

      {/* Montado só enquanto aberto: cada abertura começa com os dados do produto escolhido. */}
      {formulario !== null && (
        <FormularioProduto
          aberto
          produto={formulario === 'novo' ? undefined : formulario}
          aoFechar={() => setFormulario(null)}
        />
      )}

      <Modal opened={aDesativar !== null} onClose={() => setADesativar(null)} title="Desativar produto">
        <Text size="sm">
          {aDesativar?.nome} deixará de aparecer no registro de compras. O histórico é mantido e o produto pode ser
          reativado a qualquer momento.
        </Text>
        <Group justify="flex-end" mt="md">
          <Button variant="default" onClick={() => setADesativar(null)}>
            Voltar
          </Button>
          <Button
            color="red"
            loading={situacao.isPending}
            onClick={() => aDesativar && situacao.mutate({ id: aDesativar.id, ativo: false })}
          >
            Desativar
          </Button>
        </Group>
      </Modal>
    </>
  );
}
