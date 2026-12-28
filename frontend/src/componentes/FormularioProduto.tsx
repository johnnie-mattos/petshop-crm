import { Alert, Button, Group, Modal, NumberInput, SimpleGrid, Stack, TextInput } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { cadastrarProduto } from '../api/produtos';
import type { Produto } from '../api/tipos';
import { numeroOuNulo, type ValorDigitado } from '../utils/calculoCompra';

interface Props {
  aberto: boolean;
  aoFechar: () => void;
  /** Texto pesquisado antes de abrir a janela: preenche o código (só dígitos) ou o nome. */
  textoInicial?: string;
  /** Chamado com o produto criado, após gravar com sucesso. */
  aoSalvar?: (produto: Produto) => void;
}

/** Janela de cadastro rápido de produto de referência: nome, código e preço. */
export function FormularioProduto({ aberto, aoFechar, textoInicial = '', aoSalvar }: Props) {
  const queryClient = useQueryClient();
  const inicialEhCodigo = /^\d+$/.test(textoInicial);
  const [nome, setNome] = useState(inicialEhCodigo ? '' : textoInicial);
  const [codigo, setCodigo] = useState(inicialEhCodigo ? textoInicial : '');
  const [preco, setPreco] = useState<ValorDigitado>('');
  const [tentouEnviar, setTentouEnviar] = useState(false);

  const gravacao = useMutation({
    mutationFn: cadastrarProduto,
    onSuccess: (produto) => {
      notifications.show({ color: 'azul', message: `Produto ${produto.nome} cadastrado.` });
      queryClient.setQueryData<Produto[]>(['produtos'], (atuais) => (atuais ? [...atuais, produto] : atuais));
      queryClient.invalidateQueries({ queryKey: ['produtos'] });
      aoSalvar?.(produto);
      aoFechar();
    },
  });

  function enviar(evento: FormEvent) {
    evento.preventDefault();
    setTentouEnviar(true);
    if (!nome.trim() || !codigo.trim()) {
      return;
    }
    gravacao.mutate({
      nome: nome.trim(),
      codigo: codigo.trim(),
      categoria: null,
      marca: null,
      preco: numeroOuNulo(preco),
    });
  }

  return (
    <Modal opened={aberto} onClose={aoFechar} title="Novo produto">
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
            value={nome}
            onChange={(e) => setNome(e.currentTarget.value)}
            error={tentouEnviar && !nome.trim() && 'Informe o nome.'}
            maxLength={200}
            data-autofocus={!nome || undefined}
          />
          <SimpleGrid cols={2}>
            <TextInput
              label="Código no Open"
              withAsterisk
              value={codigo}
              onChange={(e) => setCodigo(e.currentTarget.value)}
              error={tentouEnviar && !codigo.trim() && 'Informe o código.'}
              maxLength={50}
              data-autofocus={nome ? true : undefined}
            />
            <NumberInput
              label="Preço"
              placeholder="Opcional"
              prefix="R$ "
              decimalSeparator=","
              thousandSeparator="."
              decimalScale={2}
              min={0}
              max={99999999.99}
              allowNegative={false}
              hideControls
              value={preco}
              onChange={setPreco}
            />
          </SimpleGrid>
          <Group justify="flex-end" mt="xs">
            <Button variant="default" onClick={aoFechar}>
              Cancelar
            </Button>
            <Button type="submit" loading={gravacao.isPending}>
              Salvar e adicionar
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
