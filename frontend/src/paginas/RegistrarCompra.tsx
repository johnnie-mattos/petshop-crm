import {
  Alert,
  Anchor,
  Autocomplete,
  Button,
  Card,
  Center,
  Group,
  Input,
  Loader,
  SegmentedControl,
  Select,
  SimpleGrid,
  Stack,
  Text,
  TextInput,
} from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { IconBarcode, IconCheck, IconPlus, IconShoppingCart } from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { buscarCliente } from '../api/clientes';
import { registrarCompra } from '../api/compras';
import { buscarFuncionarios } from '../api/funcionarios';
import { buscarProdutos } from '../api/produtos';
import type { DadosCompra, Produto } from '../api/tipos';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { FormularioProduto } from '../componentes/FormularioProduto';
import { SeletorCliente, type ClienteEscolhido } from '../componentes/SeletorCliente';
import { TabelaItensDaCompra } from '../componentes/TabelaItensDaCompra';
import { useAtendente } from '../contexto/AtendenteContexto';
import { itemValido, numeroOuNulo, totalDosItens, type ItemEmEdicao } from '../utils/calculoCompra';
import { agoraParaCampo, formatarMoeda, normalizarBusca, textoOuNulo } from '../utils/formatacao';

const FORMAS_DE_PAGAMENTO = ['Dinheiro', 'Pix', 'Cartão de débito', 'Cartão de crédito'];

/**
 * Tela de registro de compra. Aberta pelo menu (sem cliente) ou pela ficha do cliente,
 * com o cliente já escolhido (/compras/nova?cliente=ID).
 */
export function RegistrarCompra() {
  const navegar = useNavigate();
  const [parametros] = useSearchParams();
  const clienteId = Number(parametros.get('cliente')) || null;
  // Muda a cada registro: recria o formulário em branco para a próxima compra.
  const [sequencia, setSequencia] = useState(0);

  const { data: cliente, isLoading, isError, error } = useQuery({
    queryKey: ['cliente', clienteId],
    queryFn: () => buscarCliente(clienteId!),
    enabled: clienteId !== null,
  });

  if (isLoading) {
    return (
      <Center py="xl">
        <Loader />
      </Center>
    );
  }

  return (
    <>
      <CabecalhoDaPagina titulo="Registrar compra" icone={<IconShoppingCart size={22} />} />
      {isError ? (
        <Stack align="center" py="xl">
          <Text c="red">{error.message}</Text>
          <Anchor component={Link} to="/compras/nova">
            Registrar compra para outro cliente
          </Anchor>
        </Stack>
      ) : (
        <FormularioCompra
          key={`${clienteId}-${sequencia}`}
          clienteInicial={cliente ?? null}
          aoRegistrar={() => {
            if (clienteId === null) {
              setSequencia((atual) => atual + 1);
            } else {
              navegar(`/clientes/${clienteId}?aba=compras`);
            }
          }}
        />
      )}
    </>
  );
}

interface PropsFormulario {
  clienteInicial: ClienteEscolhido | null;
  aoRegistrar: () => void;
}

function FormularioCompra({ clienteInicial, aoRegistrar }: PropsFormulario) {
  const queryClient = useQueryClient();
  const { atendenteId } = useAtendente();

  const [cliente, setCliente] = useState(clienteInicial);
  // Null enquanto não houver troca: vale o atendente selecionado no topo da tela.
  const [vendedorTrocado, setVendedorTrocado] = useState<number | null>(null);
  const [outraData, setOutraData] = useState(false);
  const [data, setData] = useState('');
  const [formaDePagamento, setFormaDePagamento] = useState('');
  const [codigoExterno, setCodigoExterno] = useState('');
  const [itens, setItens] = useState<ItemEmEdicao[]>([]);
  const [buscaProduto, setBuscaProduto] = useState('');
  const [novoProdutoAberto, setNovoProdutoAberto] = useState(false);
  const [tentouEnviar, setTentouEnviar] = useState(false);

  const { data: funcionarios = [] } = useQuery({ queryKey: ['funcionarios'], queryFn: buscarFuncionarios });
  const produtos = useQuery({ queryKey: ['produtos'], queryFn: buscarProdutos });

  const vendedorId = vendedorTrocado ?? atendenteId;
  // Inativos ao final da lista: podem ser os vendedores de compras antigas.
  const vendedores = [...funcionarios]
    .sort((a, b) => Number(b.ativo) - Number(a.ativo))
    .map((f) => ({ value: String(f.id), label: f.ativo ? f.nome : `${f.nome} (inativo)` }));

  const produtosAtivos = (produtos.data ?? []).filter((produto) => produto.ativo);

  const erros = {
    cliente: cliente ? null : 'Escolha o cliente.',
    vendedor: vendedores.some((v) => v.value === String(vendedorId)) ? null : 'Escolha o vendedor.',
    data: outraData ? erroDaData(data) : null,
    itens: itens.length > 0 ? null : 'Adicione ao menos um produto.',
  };
  const valido = Object.values(erros).every((erro) => erro === null) && itens.every(itemValido);

  const gravacao = useMutation({
    mutationFn: (dados: DadosCompra) => registrarCompra(dados),
    onSuccess: (compra) => {
      notifications.show({
        color: 'azul',
        title: 'Compra registrada',
        message: `${cliente?.nome} · ${formatarMoeda(compra.valorTotal ?? 0)}`,
      });
      // Dados que mudam com a nova compra, em outras telas.
      queryClient.invalidateQueries({ queryKey: ['compras', compra.clienteId] });
      queryClient.invalidateQueries({ queryKey: ['produtos-frequentes', compra.clienteId] });
      queryClient.invalidateQueries({ queryKey: ['contatos-cliente', compra.clienteId] });
      queryClient.invalidateQueries({ queryKey: ['contatos-do-dia'] });
      queryClient.invalidateQueries({ queryKey: ['clientes'] });
      aoRegistrar();
    },
  });

  /** Inclui o produto na lista; se já estiver nela, soma 1 à quantidade. */
  function adicionarProduto(produto: Produto) {
    setItens((atuais) =>
      atuais.some((item) => item.produto.id === produto.id)
        ? atuais.map((item) =>
            item.produto.id === produto.id
              ? { ...item, quantidade: (numeroOuNulo(item.quantidade) ?? 0) + 1 }
              : item,
          )
        : [...atuais, { produto, quantidade: 1, valorUnitario: produto.preco ?? '', desconto: '' }],
    );
    setBuscaProduto('');
  }

  function alterarItem(produtoId: number, alteracao: Partial<ItemEmEdicao>) {
    setItens((atuais) =>
      atuais.map((item) => (item.produto.id === produtoId ? { ...item, ...alteracao } : item)),
    );
  }

  function enviar() {
    setTentouEnviar(true);
    if (!valido || !cliente || vendedorId === null) {
      return;
    }
    gravacao.mutate({
      clienteId: cliente.id,
      funcionarioId: vendedorId,
      dataDaCompra: outraData ? new Date(data).toISOString() : null,
      formaDePagamento: textoOuNulo(formaDePagamento),
      codigoExterno: textoOuNulo(codigoExterno),
      itens: itens.map((item) => ({
        produtoId: item.produto.id,
        quantidade: numeroOuNulo(item.quantidade) ?? 0,
        valorUnitario: numeroOuNulo(item.valorUnitario),
        desconto: numeroOuNulo(item.desconto),
      })),
    });
  }

  return (
    <Stack gap="md">
      <Card withBorder radius="md" p="md">
        <Stack gap="sm">
          <SimpleGrid cols={2}>
            <SeletorCliente cliente={cliente} aoEscolher={setCliente} erro={tentouEnviar && (erros.cliente ?? false)} />
            <Select
              label="Vendedor"
              withAsterisk
              placeholder="Selecione o vendedor"
              data={vendedores}
              value={vendedorId === null ? null : String(vendedorId)}
              onChange={(valor) => setVendedorTrocado(valor === null ? null : Number(valor))}
              allowDeselect={false}
              searchable
              nothingFoundMessage="Nenhum funcionário encontrado"
              error={tentouEnviar && erros.vendedor}
            />
          </SimpleGrid>
          <SimpleGrid cols={3}>
            <Input.Wrapper label="Data da compra" error={tentouEnviar && erros.data}>
              <SegmentedControl
                fullWidth
                size="sm"
                aria-label="Data da compra"
                value={outraData ? 'outra' : 'agora'}
                onChange={(valor) => {
                  setOutraData(valor === 'outra');
                  setData(agoraParaCampo());
                }}
                data={[
                  { value: 'agora', label: 'Agora' },
                  { value: 'outra', label: 'Outra data' },
                ]}
              />
              {outraData && (
                <TextInput
                  mt={6}
                  type="datetime-local"
                  aria-label="Data e hora da compra"
                  max={agoraParaCampo()}
                  value={data}
                  onChange={(e) => setData(e.currentTarget.value)}
                  error={tentouEnviar && erros.data !== null}
                />
              )}
            </Input.Wrapper>
            <Autocomplete
              label="Forma de pagamento"
              placeholder="Opcional"
              data={FORMAS_DE_PAGAMENTO}
              value={formaDePagamento}
              onChange={setFormaDePagamento}
              maxLength={30}
            />
            <TextInput
              label="Código da venda no Open"
              placeholder="Opcional"
              value={codigoExterno}
              onChange={(e) => setCodigoExterno(e.currentTarget.value)}
              maxLength={50}
            />
          </SimpleGrid>
        </Stack>
      </Card>

      <Card withBorder radius="md" p="md">
        <Group align="flex-end" gap="sm" mb="sm">
          <Select
            flex={1}
            label="Adicionar produto"
            placeholder="Busque por nome ou código"
            leftSection={<IconBarcode size={16} />}
            data={produtosAtivos.map((produto) => ({ value: String(produto.id), label: produto.nome }))}
            value={null}
            onChange={(valor) => {
              const produto = produtosAtivos.find((p) => String(p.id) === valor);
              if (produto) {
                adicionarProduto(produto);
              }
            }}
            searchable
            searchValue={buscaProduto}
            onSearchChange={setBuscaProduto}
            selectFirstOptionOnChange
            limit={30}
            filter={({ options, search, limit }) => {
              const termo = normalizarBusca(search);
              const encontrados = new Set(
                produtosAtivos
                  .filter((p) => normalizarBusca(p.nome).includes(termo) || normalizarBusca(p.codigo).includes(termo))
                  .map((p) => String(p.id)),
              );
              return options.filter((opcao) => 'value' in opcao && encontrados.has(opcao.value)).slice(0, limit);
            }}
            renderOption={({ option }) => {
              const produto = produtosAtivos.find((p) => String(p.id) === option.value);
              return (
                <Group justify="space-between" wrap="nowrap" flex={1}>
                  <div>
                    <Text size="sm">{option.label}</Text>
                    <Text size="xs" opacity={0.75}>
                      Cód. {produto?.codigo}
                    </Text>
                  </div>
                  <Text size="sm" opacity={produto?.preco == null ? 0.75 : 1}>
                    {produto?.preco == null ? 'Sem preço' : formatarMoeda(produto.preco)}
                  </Text>
                </Group>
              );
            }}
            nothingFoundMessage={
              produtos.isError
                ? 'Não foi possível carregar os produtos'
                : 'Produto não encontrado. Use "Novo produto" para cadastrar.'
            }
            error={tentouEnviar && erros.itens !== null}
          />
          <Button
            variant="light"
            leftSection={<IconPlus size={16} />}
            // Mantém o foco na busca, para que o texto digitado não seja limpo antes do clique.
            onMouseDown={(e) => e.preventDefault()}
            onClick={() => setNovoProdutoAberto(true)}
          >
            Novo produto
          </Button>
        </Group>

        {itens.length === 0 ? (
          <Text c={tentouEnviar ? 'red' : 'dimmed'} ta="center" py="lg" size="sm">
            {tentouEnviar ? erros.itens : 'Nenhum produto adicionado.'}
          </Text>
        ) : (
          <TabelaItensDaCompra
            itens={itens}
            mostrarErros={tentouEnviar}
            aoAlterar={alterarItem}
            aoRemover={(id) => setItens((atuais) => atuais.filter((item) => item.produto.id !== id))}
          />
        )}
      </Card>

      {gravacao.isError && (
        <Alert color="red" title="Não foi possível registrar a compra">
          {gravacao.error.message}
        </Alert>
      )}

      <Group justify="flex-end" gap="lg">
        <Text c="marinho.8">
          Total:{' '}
          <Text span fw={800} fz={24}>
            {formatarMoeda(totalDosItens(itens))}
          </Text>
        </Text>
        <Button
          size="md"
          color="laranja"
          leftSection={<IconCheck size={18} />}
          loading={gravacao.isPending}
          onClick={enviar}
        >
          Registrar compra
        </Button>
      </Group>

      {/* Montado só enquanto aberto: cada abertura começa com os campos limpos. */}
      {novoProdutoAberto && (
        <FormularioProduto
          aberto
          rapido
          textoInicial={buscaProduto.trim()}
          aoFechar={() => setNovoProdutoAberto(false)}
          aoSalvar={adicionarProduto}
        />
      )}
    </Stack>
  );
}

/** Valida a data informada no campo "Outra data". */
function erroDaData(data: string): string | null {
  if (!data) {
    return 'Informe a data e a hora.';
  }
  return new Date(data) > new Date() ? 'A data não pode estar no futuro.' : null;
}
