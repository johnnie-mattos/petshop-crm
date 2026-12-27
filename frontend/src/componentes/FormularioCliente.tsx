import { Alert, Button, Group, Modal, SimpleGrid, Stack, TextInput, Textarea } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { atualizarCliente, cadastrarCliente } from '../api/clientes';
import type { Cliente, DadosCliente } from '../api/tipos';
import { textoOuNulo } from '../utils/formatacao';

interface Props {
  aberto: boolean;
  aoFechar: () => void;
  /** Cliente a alterar; ausente para cadastro de novo cliente. */
  cliente?: Cliente;
  /** Chamado após gravar com sucesso. */
  aoSalvar?: (cliente: Cliente) => void;
}

interface Campos {
  nome: string;
  telefone: string;
  cpf: string;
  endereco: string;
  observacoes: string;
}

function camposIniciais(cliente?: Cliente): Campos {
  return {
    nome: cliente?.nome ?? '',
    telefone: cliente?.telefone ?? '',
    cpf: cliente?.cpf ?? '',
    endereco: cliente?.endereco ?? '',
    observacoes: cliente?.observacoes ?? '',
  };
}

/** Janela de cadastro e alteração de cliente. */
export function FormularioCliente({ aberto, aoFechar, cliente, aoSalvar }: Props) {
  const queryClient = useQueryClient();
  const [campos, setCampos] = useState<Campos>(() => camposIniciais(cliente));
  const [tentouEnviar, setTentouEnviar] = useState(false);

  const cpfDigitos = campos.cpf.replace(/\D/g, '');
  const erros = {
    nome: campos.nome.trim() ? null : 'Informe o nome.',
    telefone: campos.telefone.trim() ? null : 'Informe o telefone.',
    cpf: cpfDigitos === '' || cpfDigitos.length === 11 ? null : 'O CPF deve ter 11 dígitos.',
  };
  const valido = !erros.nome && !erros.telefone && !erros.cpf;

  const gravacao = useMutation({
    mutationFn: (dados: DadosCliente) =>
      cliente ? atualizarCliente(cliente.id, dados) : cadastrarCliente(dados),
    onSuccess: (salvo) => {
      notifications.show({
        color: 'azul',
        message: cliente ? 'Dados do cliente atualizados.' : `Cliente ${salvo.nome} cadastrado.`,
      });
      queryClient.invalidateQueries({ queryKey: ['clientes'] });
      queryClient.invalidateQueries({ queryKey: ['cliente', salvo.id] });
      aoSalvar?.(salvo);
      fechar();
    },
  });

  function alterar(campo: keyof Campos, valor: string) {
    setCampos((atuais) => ({ ...atuais, [campo]: valor }));
  }

  function fechar() {
    setCampos(camposIniciais(cliente));
    setTentouEnviar(false);
    gravacao.reset();
    aoFechar();
  }

  function enviar(evento: FormEvent) {
    evento.preventDefault();
    setTentouEnviar(true);
    if (!valido) {
      return;
    }
    gravacao.mutate({
      nome: campos.nome.trim(),
      telefone: campos.telefone.trim(),
      cpf: cpfDigitos === '' ? null : cpfDigitos,
      endereco: textoOuNulo(campos.endereco),
      observacoes: textoOuNulo(campos.observacoes),
    });
  }

  return (
    <Modal opened={aberto} onClose={fechar} title={cliente ? 'Editar cliente' : 'Novo cliente'} size="lg">
      <form onSubmit={enviar}>
        <Stack gap="sm">
          {gravacao.isError && (
            <Alert color="red" title="Não foi possível salvar">
              {gravacao.error.message}
            </Alert>
          )}
          <TextInput
            label="Nome"
            withAsterisk
            value={campos.nome}
            onChange={(e) => alterar('nome', e.currentTarget.value)}
            error={tentouEnviar && erros.nome}
            maxLength={150}
            data-autofocus
          />
          <SimpleGrid cols={2}>
            <TextInput
              label="Telefone"
              withAsterisk
              placeholder="(51) 99999-0000"
              value={campos.telefone}
              onChange={(e) => alterar('telefone', e.currentTarget.value)}
              error={tentouEnviar && erros.telefone}
              maxLength={20}
            />
            <TextInput
              label="CPF"
              placeholder="Opcional"
              value={campos.cpf}
              onChange={(e) => alterar('cpf', e.currentTarget.value)}
              error={tentouEnviar && erros.cpf}
              maxLength={14}
            />
          </SimpleGrid>
          <TextInput
            label="Endereço"
            placeholder="Opcional"
            value={campos.endereco}
            onChange={(e) => alterar('endereco', e.currentTarget.value)}
          />
          <Textarea
            label="Observações"
            placeholder="Ex.: prefere contato por mensagem"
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
