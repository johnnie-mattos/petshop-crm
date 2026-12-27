import { Group, ThemeIcon, Title } from '@mantine/core';
import type { ReactNode } from 'react';

interface Props {
  titulo: string;
  icone: ReactNode;
  /** Conteúdo à direita do título (ex.: botões). */
  acoes?: ReactNode;
  /** Conteúdo logo após o título (ex.: contador). */
  complemento?: ReactNode;
}

/** Título padrão das páginas: ícone, título e ações. */
export function CabecalhoDaPagina({ titulo, icone, acoes, complemento }: Props) {
  return (
    <Group justify="space-between" mb="md">
      <Group gap="sm">
        <ThemeIcon size={40} radius="md" variant="light" color="azul">
          {icone}
        </ThemeIcon>
        <Title order={2} c="marinho.9">
          {titulo}
        </Title>
        {complemento}
      </Group>
      {acoes}
    </Group>
  );
}
