import { Center, Paper, Stack, Text } from '@mantine/core';
import { IconTools, type Icon } from '@tabler/icons-react';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';

/** Página provisória para telas ainda não implementadas. */
export function EmConstrucao({ titulo, icone: Icone }: { titulo: string; icone: Icon }) {
  return (
    <>
      <CabecalhoDaPagina titulo={titulo} icone={<Icone size={22} />} />
      <Paper radius="md" p="xl" shadow="xs">
        <Center>
          <Stack align="center" gap={4}>
            <IconTools size={40} stroke={1.5} color="var(--mantine-color-laranja-5)" />
            <Text c="dimmed">Tela em construção.</Text>
          </Stack>
        </Center>
      </Paper>
    </>
  );
}
