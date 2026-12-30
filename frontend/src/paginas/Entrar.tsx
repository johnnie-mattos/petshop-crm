import {
  Alert,
  Anchor,
  Box,
  Button,
  Card,
  Center,
  Group,
  Loader,
  PasswordInput,
  Stack,
  Text,
  Title,
} from '@mantine/core';
import { IconArrowLeft, IconUser } from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState, type FormEvent } from 'react';
import { buscarFuncionariosDeAcesso, criarSenha, entrar } from '../api/acesso';
import type { FuncionarioDeAcesso, FuncionarioLogado } from '../api/tipos';
import { Logotipo } from '../componentes/Logotipo';
import classes from '../estilos/layout.module.css';

const TAMANHO_MINIMO = 4;
const TAMANHO_MAXIMO = 30;

interface Props {
  aoEntrar: (funcionario: FuncionarioLogado) => void;
  /** Mensagem exibida acima dos nomes (ex.: sessão encerrada). */
  aviso?: string;
}

/** Tela de entrada: escolha do nome e, em seguida, a senha. */
export function Entrar({ aoEntrar, aviso }: Props) {
  const [escolhidoId, setEscolhidoId] = useState<number | null>(null);
  const { data: funcionarios, isLoading, isError, error } = useQuery({
    queryKey: ['funcionarios-de-acesso'],
    queryFn: buscarFuncionariosDeAcesso,
  });
  const escolhido = funcionarios?.find((funcionario) => funcionario.id === escolhidoId);

  return (
    <Center mih="100vh" className={classes.principal} p="md">
      <Card withBorder radius="md" p={0} w={400}>
        <Center className={classes.menu} py="lg">
          <Logotipo />
        </Center>
        <Box p="lg">
          {aviso && (
            <Alert color="laranja" mb="md">
              {aviso}
            </Alert>
          )}
          {escolhido ? (
            <FormularioSenha
              key={`${escolhido.id}-${escolhido.temSenha}`}
              funcionario={escolhido}
              aoVoltar={() => setEscolhidoId(null)}
              aoEntrar={aoEntrar}
            />
          ) : (
            <Stack gap="sm">
              <Title order={3} ta="center" c="marinho.9">
                Quem está entrando?
              </Title>
              {isLoading && (
                <Center py="md">
                  <Loader />
                </Center>
              )}
              {isError && <Text c="red">{error.message}</Text>}
              {funcionarios?.length === 0 && (
                <Text c="dimmed" ta="center">
                  Nenhum funcionário ativo cadastrado.
                </Text>
              )}
              {funcionarios?.map((funcionario) => (
                <Button
                  key={funcionario.id}
                  size="lg"
                  variant="light"
                  leftSection={<IconUser size={20} />}
                  onClick={() => setEscolhidoId(funcionario.id)}
                >
                  {funcionario.nome}
                </Button>
              ))}
            </Stack>
          )}
        </Box>
      </Card>
    </Center>
  );
}

interface PropsSenha {
  funcionario: FuncionarioDeAcesso;
  aoVoltar: () => void;
  aoEntrar: (funcionario: FuncionarioLogado) => void;
}

/** Senha do funcionário escolhido: criação, no primeiro acesso, ou conferência. */
function FormularioSenha({ funcionario, aoVoltar, aoEntrar }: PropsSenha) {
  const queryClient = useQueryClient();
  const primeiroAcesso = !funcionario.temSenha;
  const [senha, setSenha] = useState('');
  const [confirmacao, setConfirmacao] = useState('');
  const [tentouEnviar, setTentouEnviar] = useState(false);

  const erroSenha = senha.length < TAMANHO_MINIMO ? `Use pelo menos ${TAMANHO_MINIMO} letras ou números.` : null;
  const erroConfirmacao = primeiroAcesso && confirmacao !== senha ? 'As senhas estão diferentes.' : null;

  const acesso = useMutation({
    mutationFn: () => (primeiroAcesso ? criarSenha : entrar)({ funcionarioId: funcionario.id, senha }),
    onSuccess: (logado) => {
      queryClient.invalidateQueries({ queryKey: ['funcionarios-de-acesso'] });
      aoEntrar(logado);
    },
    onError: () => {
      setSenha('');
      setConfirmacao('');
      setTentouEnviar(false);
      queryClient.invalidateQueries({ queryKey: ['funcionarios-de-acesso'] });
    },
  });

  function enviar(evento: FormEvent) {
    evento.preventDefault();
    setTentouEnviar(true);
    if (!erroSenha && !erroConfirmacao) {
      acesso.mutate();
    }
  }

  return (
    <form onSubmit={enviar}>
      <Stack gap="sm">
        <Anchor component="button" type="button" size="sm" c="marinho.6" onClick={aoVoltar}>
          <Group gap={4}>
            <IconArrowLeft size={16} /> Trocar de pessoa
          </Group>
        </Anchor>
        <Title order={3} c="marinho.9">
          Olá, {funcionario.nome}!
        </Title>
        {primeiroAcesso && (
          <Text size="sm">Este é o seu primeiro acesso. Crie uma senha para usar nas próximas vezes.</Text>
        )}
        {acesso.isError && <Alert color="red">{acesso.error.message}</Alert>}
        <PasswordInput
          label={primeiroAcesso ? 'Crie uma senha' : 'Senha'}
          size="md"
          value={senha}
          onChange={(e) => setSenha(e.currentTarget.value)}
          error={tentouEnviar && erroSenha}
          maxLength={TAMANHO_MAXIMO}
          autoComplete={primeiroAcesso ? 'new-password' : 'current-password'}
          autoFocus
          data-autofocus
        />
        {primeiroAcesso && (
          <PasswordInput
            label="Digite a senha de novo"
            size="md"
            value={confirmacao}
            onChange={(e) => setConfirmacao(e.currentTarget.value)}
            error={tentouEnviar && erroConfirmacao}
            maxLength={TAMANHO_MAXIMO}
            autoComplete="new-password"
          />
        )}
        <Button type="submit" size="md" color="laranja" loading={acesso.isPending}>
          {primeiroAcesso ? 'Criar senha e entrar' : 'Entrar'}
        </Button>
      </Stack>
    </form>
  );
}
