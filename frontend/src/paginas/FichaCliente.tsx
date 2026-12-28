import { Anchor, Badge, Button, Center, Group, Loader, Modal, Stack, Tabs, Text } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import {
  IconArrowLeft,
  IconId,
  IconPaw,
  IconPencil,
  IconPhoneCall,
  IconShoppingBag,
  IconShoppingCart,
  IconUser,
  IconUserCheck,
  IconUserOff,
} from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router';
import { alterarSituacaoCliente, buscarCliente } from '../api/clientes';
import { BotaoWhatsApp } from '../componentes/BotaoWhatsApp';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { FormularioCliente } from '../componentes/FormularioCliente';
import { SecaoCompras } from './ficha/SecaoCompras';
import { SecaoContatos } from './ficha/SecaoContatos';
import { SecaoDados } from './ficha/SecaoDados';
import { SecaoPets } from './ficha/SecaoPets';

const ABAS = ['dados', 'pets', 'compras', 'contatos'];

/** Ficha do cliente: dados, pets, compras e contatos, organizados em abas. ?aba= define a aba inicial. */
export function FichaCliente() {
  const clienteId = Number(useParams().id);
  const abaPedida = useSearchParams()[0].get('aba') ?? '';
  const queryClient = useQueryClient();
  const [edicaoAberta, setEdicaoAberta] = useState(false);
  const [confirmacaoAberta, setConfirmacaoAberta] = useState(false);

  const { data: cliente, isLoading, isError, error } = useQuery({
    queryKey: ['cliente', clienteId],
    queryFn: () => buscarCliente(clienteId),
    enabled: Number.isInteger(clienteId),
  });

  const situacao = useMutation({
    mutationFn: (ativo: boolean) => alterarSituacaoCliente(clienteId, ativo),
    onSuccess: (atualizado) => {
      queryClient.setQueryData(['cliente', clienteId], atualizado);
      queryClient.invalidateQueries({ queryKey: ['clientes'] });
      notifications.show({
        color: 'azul',
        message: atualizado.ativo ? 'Cliente reativado.' : 'Cliente desativado.',
      });
      setConfirmacaoAberta(false);
    },
    onError: (erro) => notifications.show({ color: 'red', message: erro.message }),
  });

  if (isLoading) {
    return (
      <Center py="xl">
        <Loader />
      </Center>
    );
  }
  if (isError || !cliente) {
    return (
      <Stack align="center" py="xl">
        <Text c="red">{error?.message ?? 'Cliente não encontrado.'}</Text>
        <Anchor component={Link} to="/clientes">
          Voltar para a lista de clientes
        </Anchor>
      </Stack>
    );
  }

  return (
    <>
      <Anchor component={Link} to="/clientes" size="sm" c="marinho.6">
        <Group gap={4}>
          <IconArrowLeft size={16} /> Clientes
        </Group>
      </Anchor>

      <CabecalhoDaPagina
        titulo={cliente.nome}
        icone={<IconUser size={22} />}
        complemento={
          <Group gap="xs">
            <Badge variant="light" color={cliente.ativo ? 'azul' : 'gray'}>
              {cliente.ativo ? 'Ativo' : 'Inativo'}
            </Badge>
            <BotaoWhatsApp telefone={cliente.telefone} />
          </Group>
        }
        acoes={
          <Group gap="xs">
            <Button
              component={Link}
              to={`/compras/nova?cliente=${cliente.id}`}
              color="laranja"
              leftSection={<IconShoppingCart size={16} />}
            >
              Registrar compra
            </Button>
            <Button variant="default" leftSection={<IconPencil size={16} />} onClick={() => setEdicaoAberta(true)}>
              Editar
            </Button>
            {cliente.ativo ? (
              <Button
                variant="light"
                color="red"
                leftSection={<IconUserOff size={16} />}
                onClick={() => setConfirmacaoAberta(true)}
              >
                Desativar
              </Button>
            ) : (
              <Button
                variant="light"
                leftSection={<IconUserCheck size={16} />}
                loading={situacao.isPending}
                onClick={() => situacao.mutate(true)}
              >
                Reativar
              </Button>
            )}
          </Group>
        }
      />

      <Tabs defaultValue={ABAS.includes(abaPedida) ? abaPedida : 'dados'} variant="outline" radius="md" keepMounted={false}>
        <Tabs.List mb="md">
          <Tabs.Tab value="dados" leftSection={<IconId size={16} />}>
            Dados
          </Tabs.Tab>
          <Tabs.Tab value="pets" leftSection={<IconPaw size={16} />}>
            Pets
          </Tabs.Tab>
          <Tabs.Tab value="compras" leftSection={<IconShoppingBag size={16} />}>
            Compras
          </Tabs.Tab>
          <Tabs.Tab value="contatos" leftSection={<IconPhoneCall size={16} />}>
            Contatos
          </Tabs.Tab>
        </Tabs.List>
        <Tabs.Panel value="dados">
          <SecaoDados cliente={cliente} />
        </Tabs.Panel>
        <Tabs.Panel value="pets">
          <SecaoPets clienteId={cliente.id} />
        </Tabs.Panel>
        <Tabs.Panel value="compras">
          <SecaoCompras clienteId={cliente.id} />
        </Tabs.Panel>
        <Tabs.Panel value="contatos">
          <SecaoContatos clienteId={cliente.id} clienteAtivo={cliente.ativo} />
        </Tabs.Panel>
      </Tabs>

      {/* key: recria o formulário com os dados atuais a cada abertura */}
      <FormularioCliente
        key={`${cliente.id}-${edicaoAberta}`}
        aberto={edicaoAberta}
        aoFechar={() => setEdicaoAberta(false)}
        cliente={cliente}
      />

      <Modal opened={confirmacaoAberta} onClose={() => setConfirmacaoAberta(false)} title="Desativar cliente">
        <Text size="sm">
          {cliente.nome} deixará de aparecer na lista de clientes e não receberá novos contatos automáticos.
          O histórico é mantido e o cliente pode ser reativado a qualquer momento.
        </Text>
        <Group justify="flex-end" mt="md">
          <Button variant="default" onClick={() => setConfirmacaoAberta(false)}>
            Voltar
          </Button>
          <Button color="red" loading={situacao.isPending} onClick={() => situacao.mutate(false)}>
            Desativar
          </Button>
        </Group>
      </Modal>
    </>
  );
}
