import { Badge, Button, Card, Group, Loader, SimpleGrid, Stack, Text } from '@mantine/core';
import { IconPaw, IconPlus } from '@tabler/icons-react';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { buscarPetsDoCliente } from '../../api/clientes';
import type { Pet } from '../../api/tipos';
import { FormularioPet } from '../../componentes/FormularioPet';
import { formatarData } from '../../utils/formatacao';

/** Idade aproximada a partir da data de nascimento: "3 anos", "8 meses". */
function idade(dataDeNascimento: string): string {
  const nascimento = new Date(`${dataDeNascimento}T00:00:00`);
  const hoje = new Date();
  let meses = (hoje.getFullYear() - nascimento.getFullYear()) * 12 + hoje.getMonth() - nascimento.getMonth();
  if (hoje.getDate() < nascimento.getDate()) {
    meses -= 1;
  }
  if (meses < 12) {
    return meses === 1 ? '1 mês' : `${Math.max(meses, 0)} meses`;
  }
  const anos = Math.floor(meses / 12);
  return anos === 1 ? '1 ano' : `${anos} anos`;
}

function CartaoPet({ pet }: { pet: Pet }) {
  const detalhes = [pet.especie, pet.raca, pet.porte].filter(Boolean).join(' · ');
  return (
    <Card withBorder radius="md" p="sm">
      <Group gap="xs" mb={4}>
        <IconPaw size={18} color="var(--mantine-color-laranja-6)" />
        <Text fw={700} c="marinho.8">
          {pet.nome ?? 'Sem nome'}
        </Text>
        {!pet.ativo && (
          <Badge size="xs" color="gray" variant="light">
            Inativo
          </Badge>
        )}
      </Group>
      <Text size="sm" c={detalhes ? undefined : 'dimmed'}>
        {detalhes || 'Espécie e raça não informadas'}
      </Text>
      {pet.dataDeNascimento && (
        <Text size="xs" c="dimmed">
          Nascimento: {formatarData(pet.dataDeNascimento)} ({idade(pet.dataDeNascimento)})
        </Text>
      )}
      {pet.observacoes && (
        <Text size="xs" mt={4}>
          {pet.observacoes}
        </Text>
      )}
    </Card>
  );
}

/** Aba "Pets": pets do cliente e cadastro de novo pet. */
export function SecaoPets({ clienteId }: { clienteId: number }) {
  const [formularioAberto, setFormularioAberto] = useState(false);
  const { data: pets, isLoading, isError } = useQuery({
    queryKey: ['pets', clienteId],
    queryFn: () => buscarPetsDoCliente(clienteId),
  });

  return (
    <Stack gap="sm">
      <Group justify="flex-end">
        <Button size="xs" variant="light" leftSection={<IconPlus size={16} />} onClick={() => setFormularioAberto(true)}>
          Novo pet
        </Button>
      </Group>
      {isLoading && <Loader size="sm" />}
      {isError && <Text c="red">Não foi possível carregar os pets.</Text>}
      {pets && pets.length === 0 && (
        <Text c="dimmed" ta="center" py="md">
          Nenhum pet cadastrado.
        </Text>
      )}
      {pets && pets.length > 0 && (
        <SimpleGrid cols={{ base: 2, lg: 3 }}>
          {pets.map((pet) => (
            <CartaoPet key={pet.id} pet={pet} />
          ))}
        </SimpleGrid>
      )}
      <FormularioPet clienteId={clienteId} aberto={formularioAberto} aoFechar={() => setFormularioAberto(false)} />
    </Stack>
  );
}
