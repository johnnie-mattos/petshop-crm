import { Alert, Button, Group, Modal, Stack, TextInput, Textarea } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { agendarContato } from '../api/clientes';
import { hojeIso, textoOuNulo } from '../utils/formatacao';

interface Props {
  clienteId: number;
  aberto: boolean;
  aoFechar: () => void;
}

/** Janela de agendamento manual de contato. */
export function FormularioAgendamento({ clienteId, aberto, aoFechar }: Props) {
  const queryClient = useQueryClient();
  const [data, setData] = useState(hojeIso);
  const [motivo, setMotivo] = useState('');
  const [observacoes, setObservacoes] = useState('');

  const gravacao = useMutation({
    mutationFn: () =>
      agendarContato(clienteId, {
        dataDoContato: data || null,
        motivo: textoOuNulo(motivo),
        observacoes: textoOuNulo(observacoes),
      }),
    onSuccess: () => {
      notifications.show({ color: 'azul', message: 'Contato agendado.' });
      queryClient.invalidateQueries({ queryKey: ['contatos-cliente', clienteId] });
      queryClient.invalidateQueries({ queryKey: ['contatos-do-dia'] });
      fechar();
    },
  });

  function fechar() {
    setData(hojeIso());
    setMotivo('');
    setObservacoes('');
    gravacao.reset();
    aoFechar();
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault();
    gravacao.mutate();
  }

  return (
    <Modal opened={aberto} onClose={fechar} title="Agendar contato">
      <form onSubmit={enviar}>
        <Stack gap="sm">
          {gravacao.isError && (
            <Alert color="red" title="Não foi possível agendar">
              {gravacao.error.message}
            </Alert>
          )}
          <TextInput
            label="Data do contato"
            type="date"
            min={hojeIso()}
            value={data}
            onChange={(e) => setData(e.currentTarget.value)}
          />
          <TextInput
            label="Motivo"
            placeholder="Ex.: avisar chegada da ração"
            value={motivo}
            onChange={(e) => setMotivo(e.currentTarget.value)}
            maxLength={200}
            data-autofocus
          />
          <Textarea
            label="Observações"
            autosize
            minRows={2}
            value={observacoes}
            onChange={(e) => setObservacoes(e.currentTarget.value)}
          />
          <Group justify="flex-end" mt="xs">
            <Button variant="default" onClick={fechar}>
              Cancelar
            </Button>
            <Button type="submit" loading={gravacao.isPending}>
              Agendar
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
