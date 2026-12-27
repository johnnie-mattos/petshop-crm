import {
  Anchor,
  Badge,
  Button,
  Card,
  Center,
  Group,
  Loader,
  Pagination,
  Stack,
  Switch,
  Table,
  Text,
  TextInput,
} from '@mantine/core';
import { useDebouncedValue } from '@mantine/hooks';
import { IconPlus, IconSearch, IconUsers } from '@tabler/icons-react';
import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { buscarClientes } from '../api/clientes';
import { BotaoWhatsApp } from '../componentes/BotaoWhatsApp';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { FormularioCliente } from '../componentes/FormularioCliente';
import { formatarDataDeInstante } from '../utils/formatacao';

const POR_PAGINA = 10;

/** Lista e busca de clientes, com cadastro de novo cliente. */
export function Clientes() {
  const navegar = useNavigate();
  const [busca, setBusca] = useState('');
  // Espera 300 ms sem digitação antes de consultar a API.
  const [buscaAtrasada] = useDebouncedValue(busca, 300);
  const [incluirInativos, setIncluirInativos] = useState(false);
  const [pagina, setPagina] = useState(1);
  const [novoAberto, setNovoAberto] = useState(false);

  const { data: clientes, isLoading, isError, error, isFetching } = useQuery({
    queryKey: ['clientes', buscaAtrasada, incluirInativos],
    queryFn: () => buscarClientes(buscaAtrasada, incluirInativos),
    placeholderData: keepPreviousData,
  });

  const total = clientes?.length ?? 0;
  const totalDePaginas = Math.max(1, Math.ceil(total / POR_PAGINA));
  const paginaAtual = Math.min(pagina, totalDePaginas);
  const visiveis = clientes?.slice((paginaAtual - 1) * POR_PAGINA, paginaAtual * POR_PAGINA) ?? [];

  return (
    <>
      <CabecalhoDaPagina
        titulo="Clientes"
        icone={<IconUsers size={22} />}
        complemento={
          <Badge variant="light" color="marinho" size="lg">
            {total}
          </Badge>
        }
        acoes={
          <Button leftSection={<IconPlus size={18} />} color="laranja" onClick={() => setNovoAberto(true)}>
            Novo cliente
          </Button>
        }
      />

      <Card withBorder radius="md" p="md">
        <Group mb="md" align="center">
          <TextInput
            flex={1}
            placeholder="Buscar por nome, telefone, CPF ou nome do pet"
            leftSection={isFetching ? <Loader size={14} /> : <IconSearch size={16} />}
            value={busca}
            onChange={(e) => {
              setBusca(e.currentTarget.value);
              setPagina(1);
            }}
            aria-label="Buscar clientes"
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
            Não foi possível carregar os clientes: {error.message}
          </Text>
        )}
        {clientes && total === 0 && (
          <Text c="dimmed" ta="center" py="xl">
            {buscaAtrasada ? 'Nenhum cliente encontrado para essa busca.' : 'Nenhum cliente cadastrado.'}
          </Text>
        )}

        {total > 0 && (
          <Stack gap="sm">
            <Table highlightOnHover verticalSpacing="xs">
              <Table.Thead>
                <Table.Tr>
                  <Table.Th>Nome</Table.Th>
                  <Table.Th>Telefone</Table.Th>
                  <Table.Th>Última compra</Table.Th>
                  <Table.Th>Situação</Table.Th>
                </Table.Tr>
              </Table.Thead>
              <Table.Tbody>
                {visiveis.map((cliente) => (
                  <Table.Tr
                    key={cliente.id}
                    style={{ cursor: 'pointer' }}
                    onClick={() => navegar(`/clientes/${cliente.id}`)}
                  >
                    <Table.Td>
                      <Anchor component={Link} to={`/clientes/${cliente.id}`} fw={600} c="marinho.8">
                        {cliente.nome}
                      </Anchor>
                    </Table.Td>
                    <Table.Td>
                      {/* stopPropagation: o clique no WhatsApp não abre a ficha */}
                      <Group gap={6} wrap="nowrap" onClick={(e) => e.stopPropagation()}>
                        <Text size="sm">{cliente.telefone}</Text>
                        <BotaoWhatsApp telefone={cliente.telefone} />
                      </Group>
                    </Table.Td>
                    <Table.Td>
                      <Text size="sm" c={cliente.ultimaCompra ? undefined : 'dimmed'}>
                        {cliente.ultimaCompra ? formatarDataDeInstante(cliente.ultimaCompra) : 'Nunca comprou'}
                      </Text>
                    </Table.Td>
                    <Table.Td>
                      <Badge variant="light" color={cliente.ativo ? 'azul' : 'gray'}>
                        {cliente.ativo ? 'Ativo' : 'Inativo'}
                      </Badge>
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

      <FormularioCliente
        aberto={novoAberto}
        aoFechar={() => setNovoAberto(false)}
        aoSalvar={(cliente) => navegar(`/clientes/${cliente.id}`)}
      />
    </>
  );
}
