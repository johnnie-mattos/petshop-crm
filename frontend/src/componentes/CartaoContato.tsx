import { Badge, Button, Group, Paper, Stack, Text, Textarea, Tooltip } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { IconCheck, IconPhoneOff, IconX } from '@tabler/icons-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type ReactNode } from 'react';
import { registrarExecucao } from '../api/contatos';
import type { Contato, ExecucaoContato } from '../api/tipos';
import { useAtendente } from '../contexto/AtendenteContexto';
import { diasDeAtraso, formatarData } from '../utils/formatacao';
import { BotaoWhatsApp } from './BotaoWhatsApp';
import { ProdutosFrequentes } from './ProdutosFrequentes';

type Resultado = ExecucaoContato['resultado'];

const ROTULOS: Record<Resultado, string> = {
  realizado: 'Contato registrado como realizado.',
  nao_atendeu: 'Tentativa registrada: cliente não atendeu.',
  cancelado: 'Contato cancelado.',
};

/** Um contato pendente da tela do dia: dados do cliente, produtos frequentes e ações. */
export function CartaoContato({ contato }: { contato: Contato }) {
  const { atendenteId } = useAtendente();
  const [observacoes, setObservacoes] = useState('');
  const queryClient = useQueryClient();

  const execucao = useMutation({
    mutationFn: (resultado: Resultado) =>
      registrarExecucao(contato.id, {
        funcionarioId: atendenteId as number,
        resultado,
        observacoes: observacoes.trim() || null,
      }),
    onSuccess: (_contatoAtualizado, resultado) => {
      notifications.show({ color: 'azul', message: `${contato.clienteNome}: ${ROTULOS[resultado]}` });
      queryClient.invalidateQueries({ queryKey: ['contatos-do-dia'] });
    },
    onError: (erro) => {
      notifications.show({ color: 'red', title: 'Não foi possível registrar', message: erro.message });
    },
  });

  const atraso = diasDeAtraso(contato.dataDoContato);
  const semAtendente = atendenteId === null;
  const dicaSemAtendente = 'Selecione o atendente no topo da tela';

  function botao(resultado: Resultado, rotulo: string, cor: string, icone: ReactNode) {
    return (
      <Tooltip label={dicaSemAtendente} disabled={!semAtendente}>
        <Button
          size="xs"
          px="sm"
          color={cor}
          variant={resultado === 'realizado' ? 'filled' : 'light'}
          leftSection={icone}
          disabled={semAtendente}
          loading={execucao.isPending && execucao.variables === resultado}
          onClick={() => execucao.mutate(resultado)}
        >
          {rotulo}
        </Button>
      </Tooltip>
    );
  }

  return (
    <Paper
      radius="md"
      p="sm"
      shadow="xs"
      style={{ borderLeft: `4px solid var(--mantine-color-${atraso > 0 ? 'laranja' : 'azul'}-5)` }}
    >
      <Group align="flex-start" justify="space-between" wrap="nowrap" gap="md">
        <Stack gap={4} style={{ flex: 1, minWidth: 0 }}>
          <Group gap="xs">
            <Text fw={700} size="md" c="marinho.9" truncate>
              {contato.clienteNome}
            </Text>
            {atraso > 0 && (
              <Badge color="laranja" variant="light" size="sm">
                {atraso === 1 ? 'Atrasado 1 dia' : `Atrasado ${atraso} dias`}
              </Badge>
            )}
          </Group>
          <Group gap="xs">
            <Text size="sm" ff="monospace">
              {contato.clienteTelefone}
            </Text>
            <BotaoWhatsApp telefone={contato.clienteTelefone} />
          </Group>
          <Text size="xs" c="dimmed">
            {contato.motivo ?? 'Sem motivo informado'} · previsto para {formatarData(contato.dataDoContato)}
          </Text>
          <Text size="xs" fw={600} mt={4}>
            Costuma levar:
          </Text>
          <ProdutosFrequentes clienteId={contato.clienteId} />
        </Stack>

        <Stack gap={6} w={350} style={{ flexShrink: 0 }}>
          <Textarea
            placeholder="Observação (opcional)"
            aria-label={`Observação do contato com ${contato.clienteNome}`}
            size="xs"
            autosize
            minRows={2}
            maxRows={4}
            value={observacoes}
            onChange={(evento) => setObservacoes(evento.currentTarget.value)}
          />
          <Group gap={6} justify="flex-end" wrap="nowrap">
            {botao('realizado', 'Realizado', 'azul', <IconCheck size={14} />)}
            {botao('nao_atendeu', 'Não atendeu', 'laranja', <IconPhoneOff size={14} />)}
            {botao('cancelado', 'Cancelar', 'gray', <IconX size={14} />)}
          </Group>
        </Stack>
      </Group>
    </Paper>
  );
}
