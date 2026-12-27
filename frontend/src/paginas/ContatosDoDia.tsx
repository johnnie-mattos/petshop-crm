import { Alert, Badge, Button, Center, Loader, Paper, SimpleGrid, Stack, Text } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import {
  IconAlertCircle,
  IconAlertTriangle,
  IconCalendarEvent,
  IconMoodSmile,
  IconPhoneCall,
  IconRefresh,
} from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { buscarContatosDoDia, gerarContatos } from '../api/contatos';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { CartaoContato } from '../componentes/CartaoContato';
import { CartaoIndicador } from '../componentes/CartaoIndicador';
import { useAtendente } from '../contexto/AtendenteContexto';
import { diasDeAtraso } from '../utils/formatacao';

/** Tela inicial: contatos pendentes de hoje e dos dias anteriores. */
export function ContatosDoDia() {
  const { atendenteId } = useAtendente();
  const queryClient = useQueryClient();
  const { data: contatos, isLoading, isError, error } = useQuery({
    queryKey: ['contatos-do-dia'],
    queryFn: buscarContatosDoDia,
  });

  const geracao = useMutation({
    mutationFn: gerarContatos,
    onSuccess: ({ contatosCriados }) => {
      notifications.show({
        color: 'azul',
        message:
          contatosCriados === 0
            ? 'Nenhum contato novo: todos os clientes estão em dia.'
            : `${contatosCriados} contato(s) novo(s) gerado(s).`,
      });
      queryClient.invalidateQueries({ queryKey: ['contatos-do-dia'] });
    },
    onError: (erro) => notifications.show({ color: 'red', message: erro.message }),
  });

  const atrasados = contatos?.filter((contato) => diasDeAtraso(contato.dataDoContato) > 0).length ?? 0;
  const total = contatos?.length ?? 0;

  return (
    <>
      <CabecalhoDaPagina
        titulo="Contatos do dia"
        icone={<IconPhoneCall size={22} />}
        acoes={
          <Button
            leftSection={<IconRefresh size={16} />}
            loading={geracao.isPending}
            onClick={() => geracao.mutate()}
          >
            Gerar contatos
          </Button>
        }
      />

      <Stack gap="md">
        <SimpleGrid cols={3} spacing="md">
          <CartaoIndicador valor={total} rotulo="Contatos pendentes" icone={<IconPhoneCall size={20} />} cor="azul" />
          <CartaoIndicador
            valor={total - atrasados}
            rotulo="Previstos para hoje"
            icone={<IconCalendarEvent size={20} />}
            cor="teal"
          />
          <CartaoIndicador
            valor={atrasados}
            rotulo="Atrasados"
            icone={<IconAlertTriangle size={20} />}
            cor="laranja"
          />
        </SimpleGrid>

        {atendenteId === null && (
          <Alert color="laranja" icon={<IconAlertCircle size={18} />} p="xs" radius="md">
            Selecione o atendente no topo da tela para registrar o resultado dos contatos.
          </Alert>
        )}

        {isLoading && (
          <Center py="xl">
            <Loader />
          </Center>
        )}

        {isError && (
          <Alert color="red" title="Erro ao carregar os contatos" icon={<IconAlertCircle size={18} />}>
            {error.message}
          </Alert>
        )}

        {contatos?.length === 0 && (
          <Paper radius="md" p="xl" shadow="xs">
            <Center>
              <Stack align="center" gap={4}>
                <IconMoodSmile size={40} stroke={1.5} color="var(--mantine-color-azul-6)" />
                <Text fw={700}>Nenhum contato pendente.</Text>
                <Text size="sm" c="dimmed">
                  Use "Gerar contatos" para verificar clientes sem compras recentes.
                </Text>
              </Stack>
            </Center>
          </Paper>
        )}

        {contatos && contatos.length > 0 && (
          <Text size="sm" c="dimmed" fw={600}>
            Lista de contatos{' '}
            <Badge variant="light" color="azul" size="sm" ml={4}>
              {total}
            </Badge>
          </Text>
        )}

        {contatos?.map((contato) => <CartaoContato key={contato.id} contato={contato} />)}
      </Stack>
    </>
  );
}
