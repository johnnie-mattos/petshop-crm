import { Alert, Autocomplete, Button, Group, Modal, NumberInput, SimpleGrid, Stack, TextInput } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { atualizarProduto, buscarProdutos, cadastrarProduto } from '../api/produtos';
import type { DadosProduto, Produto } from '../api/tipos';
import { numeroOuNulo, type ValorDigitado } from '../utils/calculoCompra';
import { textoOuNulo, valoresDistintos } from '../utils/formatacao';

interface Props {
  aberto: boolean;
  aoFechar: () => void;
  /** Produto a alterar; ausente para cadastro de novo produto. */
  produto?: Produto;
  /** Cadastro rápido, usado no registro de compra: oculta categoria e marca. */
  rapido?: boolean;
  /** Texto pesquisado antes de abrir a janela: preenche o código (só dígitos) ou o nome. */
  textoInicial?: string;
  /** Chamado com o produto gravado, após gravar com sucesso. */
  aoSalvar?: (produto: Produto) => void;
}

/** Janela de cadastro e alteração de produto de referência. */
export function FormularioProduto({
  aberto,
  aoFechar,
  produto,
  rapido = false,
  textoInicial = '',
  aoSalvar,
}: Props) {
  const queryClient = useQueryClient();
  const inicialEhCodigo = /^\d+$/.test(textoInicial);
  const [nome, setNome] = useState(produto?.nome ?? (inicialEhCodigo ? '' : textoInicial));
  const [codigo, setCodigo] = useState(produto?.codigo ?? (inicialEhCodigo ? textoInicial : ''));
  const [preco, setPreco] = useState<ValorDigitado>(produto?.preco ?? '');
  const [categoria, setCategoria] = useState(produto?.categoria ?? '');
  const [marca, setMarca] = useState(produto?.marca ?? '');
  const [tentouEnviar, setTentouEnviar] = useState(false);

  // Valores já usados em outros produtos: sugeridos para evitar grafias diferentes do mesmo termo.
  const { data: produtos = [] } = useQuery({ queryKey: ['produtos'], queryFn: buscarProdutos });

  const gravacao = useMutation({
    mutationFn: (dados: DadosProduto) =>
      produto ? atualizarProduto(produto.id, dados) : cadastrarProduto(dados),
    onSuccess: (salvo) => {
      notifications.show({ color: 'azul', message: `Produto ${salvo.nome} ${produto ? 'atualizado' : 'cadastrado'}.` });
      queryClient.invalidateQueries({ queryKey: ['produtos'] });
      // O nome do produto também aparece no histórico e nos produtos frequentes.
      queryClient.invalidateQueries({ queryKey: ['compras'] });
      queryClient.invalidateQueries({ queryKey: ['produtos-frequentes'] });
      aoSalvar?.(salvo);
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
      categoria: textoOuNulo(categoria),
      marca: textoOuNulo(marca),
      preco: numeroOuNulo(preco),
    });
  }

  return (
    <Modal opened={aberto} onClose={aoFechar} title={produto ? 'Editar produto' : 'Novo produto'}>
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
            data-autofocus={produto || !textoInicial || inicialEhCodigo ? true : undefined}
          />
          <SimpleGrid cols={2}>
            <TextInput
              label="Código no Open"
              withAsterisk
              value={codigo}
              onChange={(e) => setCodigo(e.currentTarget.value)}
              error={tentouEnviar && !codigo.trim() && 'Informe o código.'}
              maxLength={50}
              data-autofocus={!produto && textoInicial && !inicialEhCodigo ? true : undefined}
            />
            <NumberInput
              label="Preço"
              placeholder="Opcional"
              prefix="R$ "
              decimalSeparator=","
              thousandSeparator="."
              decimalScale={2}
              fixedDecimalScale
              min={0}
              max={99999999.99}
              allowNegative={false}
              hideControls
              value={preco}
              onChange={setPreco}
            />
          </SimpleGrid>
          {!rapido && (
            <SimpleGrid cols={2}>
              <Autocomplete
                label="Categoria"
                placeholder="Opcional"
                data={valoresDistintos(produtos.map((p) => p.categoria))}
                value={categoria}
                onChange={setCategoria}
                maxLength={80}
              />
              <Autocomplete
                label="Marca"
                placeholder="Opcional"
                data={valoresDistintos(produtos.map((p) => p.marca))}
                value={marca}
                onChange={setMarca}
                maxLength={80}
              />
            </SimpleGrid>
          )}
          <Group justify="flex-end" mt="xs">
            <Button variant="default" onClick={aoFechar}>
              Cancelar
            </Button>
            <Button type="submit" loading={gravacao.isPending}>
              {rapido ? 'Salvar e adicionar' : 'Salvar'}
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
