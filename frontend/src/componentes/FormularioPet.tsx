import { Alert, Button, Group, Modal, Select, SimpleGrid, Stack, TextInput, Textarea } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { cadastrarPet } from '../api/clientes';
import { hojeIso, textoOuNulo } from '../utils/formatacao';

interface Props {
  clienteId: number;
  aberto: boolean;
  aoFechar: () => void;
}

const CAMPOS_VAZIOS = { nome: '', especie: '', raca: '', porte: '', dataDeNascimento: '', observacoes: '' };

/** Janela de cadastro de pet. Nenhum campo é obrigatório (dicionário de dados, seção 3). */
export function FormularioPet({ clienteId, aberto, aoFechar }: Props) {
  const queryClient = useQueryClient();
  const [campos, setCampos] = useState(CAMPOS_VAZIOS);

  const gravacao = useMutation({
    mutationFn: () =>
      cadastrarPet(clienteId, {
        nome: textoOuNulo(campos.nome),
        especie: textoOuNulo(campos.especie),
        raca: textoOuNulo(campos.raca),
        porte: textoOuNulo(campos.porte),
        dataDeNascimento: textoOuNulo(campos.dataDeNascimento),
        observacoes: textoOuNulo(campos.observacoes),
      }),
    onSuccess: (pet) => {
      notifications.show({ color: 'azul', message: `Pet ${pet.nome ?? 'sem nome'} cadastrado.` });
      queryClient.invalidateQueries({ queryKey: ['pets', clienteId] });
      fechar();
    },
  });

  function alterar(campo: keyof typeof CAMPOS_VAZIOS, valor: string) {
    setCampos((atuais) => ({ ...atuais, [campo]: valor }));
  }

  function fechar() {
    setCampos(CAMPOS_VAZIOS);
    gravacao.reset();
    aoFechar();
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault();
    gravacao.mutate();
  }

  return (
    <Modal opened={aberto} onClose={fechar} title="Novo pet" size="lg">
      <form onSubmit={enviar}>
        <Stack gap="sm">
          {gravacao.isError && (
            <Alert color="red" title="Não foi possível salvar">
              {gravacao.error.message}
            </Alert>
          )}
          <SimpleGrid cols={2}>
            <TextInput
              label="Nome"
              value={campos.nome}
              onChange={(e) => alterar('nome', e.currentTarget.value)}
              maxLength={100}
              data-autofocus
            />
            <Select
              label="Espécie"
              placeholder="Selecione ou digite"
              data={['cachorro', 'gato', 'ave', 'roedor', 'peixe', 'réptil']}
              value={campos.especie || null}
              onChange={(valor) => alterar('especie', valor ?? '')}
              searchable
              clearable
            />
            <TextInput
              label="Raça"
              value={campos.raca}
              onChange={(e) => alterar('raca', e.currentTarget.value)}
              maxLength={80}
            />
            <Select
              label="Porte"
              data={['pequeno', 'médio', 'grande']}
              value={campos.porte || null}
              onChange={(valor) => alterar('porte', valor ?? '')}
              clearable
            />
            <TextInput
              label="Data de nascimento"
              type="date"
              max={hojeIso()}
              value={campos.dataDeNascimento}
              onChange={(e) => alterar('dataDeNascimento', e.currentTarget.value)}
            />
          </SimpleGrid>
          <Textarea
            label="Observações"
            placeholder="Ex.: alergias, temperamento, data de nascimento aproximada"
            autosize
            minRows={2}
            value={campos.observacoes}
            onChange={(e) => alterar('observacoes', e.currentTarget.value)}
          />
          <Group justify="flex-end" mt="xs">
            <Button variant="default" onClick={fechar}>
              Cancelar
            </Button>
            <Button type="submit" loading={gravacao.isPending}>
              Salvar
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
