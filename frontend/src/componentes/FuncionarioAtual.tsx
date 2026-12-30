import { Button, Group, Text } from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { IconLogout, IconUser } from '@tabler/icons-react';
import { useMutation } from '@tanstack/react-query';
import { useAcesso } from '../contexto/AcessoContexto';

/** Nome de quem entrou no sistema e botão de saída (barra superior). */
export function FuncionarioAtual() {
  const { funcionario, sair } = useAcesso();
  const saida = useMutation({
    mutationFn: sair,
    onError: (erro) => notifications.show({ color: 'red', message: erro.message }),
  });

  return (
    <Group gap="sm">
      <Group gap={6}>
        <IconUser size={18} />
        <Text size="sm" fw={600}>
          {funcionario.nome}
        </Text>
      </Group>
      <Button
        size="xs"
        variant="default"
        leftSection={<IconLogout size={16} />}
        loading={saida.isPending}
        onClick={() => saida.mutate()}
      >
        Sair
      </Button>
    </Group>
  );
}
