import { Group, Text } from '@mantine/core';

/** Marca do sistema: hexágono laranja com pegada, seguido do nome. */
export function Logotipo() {
  return (
    <Group gap={10} wrap="nowrap">
      <svg width="40" height="40" viewBox="0 0 64 64" aria-hidden="true">
        <polygon points="32,3 57,17.5 57,46.5 32,61 7,46.5 7,17.5" fill="#f87919" />
        <polygon points="32,10 51,21 51,43 32,54 13,43 13,21" fill="#ffffff" />
        <g fill="#f87919">
          <ellipse cx="32" cy="38" rx="8.5" ry="7" />
          <circle cx="22.5" cy="28" r="3.6" />
          <circle cx="28.5" cy="22" r="3.6" />
          <circle cx="35.5" cy="22" r="3.6" />
          <circle cx="41.5" cy="28" r="3.6" />
        </g>
      </svg>
      <Text fw={800} size="lg" c="white" lh={1.1}>
        PetShop{' '}
        <Text span inherit c="azul.4">
          CRM
        </Text>
      </Text>
    </Group>
  );
}
