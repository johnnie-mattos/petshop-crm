import { ActionIcon, Tooltip } from '@mantine/core';
import { IconBrandWhatsapp } from '@tabler/icons-react';
import { linkWhatsApp } from '../utils/formatacao';

/**
 * Abre a conversa com o cliente no WhatsApp (Web ou aplicativo), em nova aba.
 * Não envia mensagem: apenas abre a conversa.
 */
export function BotaoWhatsApp({ telefone }: { telefone: string }) {
  const link = linkWhatsApp(telefone);
  if (!link) {
    return null;
  }
  return (
    <Tooltip label="Abrir conversa no WhatsApp">
      <ActionIcon
        component="a"
        href={link}
        target="_blank"
        rel="noopener noreferrer"
        color="green"
        variant="light"
        size="md"
        aria-label="Abrir conversa no WhatsApp"
      >
        <IconBrandWhatsapp size={18} />
      </ActionIcon>
    </Tooltip>
  );
}
