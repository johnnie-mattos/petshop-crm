import { Group, Paper, Text, ThemeIcon } from '@mantine/core';
import type { ReactNode } from 'react';

interface Props {
  valor: number | string;
  rotulo: string;
  icone: ReactNode;
  /** Cor do Mantine (ex.: "azul", "laranja"), usada no ícone e na borda inferior. */
  cor: string;
}

/** Indicador numérico com ícone e borda inferior colorida. */
export function CartaoIndicador({ valor, rotulo, icone, cor }: Props) {
  return (
    <Paper
      radius="md"
      p="sm"
      shadow="xs"
      style={{ borderBottom: `4px solid var(--mantine-color-${cor}-5)` }}
    >
      <Group gap="sm" wrap="nowrap">
        <ThemeIcon size={38} radius="md" variant="light" color={cor}>
          {icone}
        </ThemeIcon>
        <div>
          <Text fw={800} size="xl" lh={1.1} c="marinho.9">
            {valor}
          </Text>
          <Text size="xs" c="dimmed" fw={600}>
            {rotulo}
          </Text>
        </div>
      </Group>
    </Paper>
  );
}
