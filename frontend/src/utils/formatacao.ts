/** Converte "AAAA-MM-DD" em Date no fuso local (sem deslocamento de UTC). */
function dataLocal(data: string): Date {
  const [ano, mes, dia] = data.split('-').map(Number);
  return new Date(ano, mes - 1, dia);
}

/** "2026-12-20" → "20/12/2026". */
export function formatarData(data: string): string {
  return dataLocal(data).toLocaleDateString('pt-BR');
}

/** Instante ISO (ex.: "2026-11-20T20:32:13Z") → "20/11/2026", no horário local. */
export function formatarDataDeInstante(instante: string): string {
  return new Date(instante).toLocaleDateString('pt-BR');
}

/** Dias entre a data informada e hoje (positivo quando a data já passou). */
export function diasDeAtraso(data: string): number {
  const hoje = new Date();
  hoje.setHours(0, 0, 0, 0);
  const milissegundosPorDia = 24 * 60 * 60 * 1000;
  return Math.round((hoje.getTime() - dataLocal(data).getTime()) / milissegundosPorDia);
}

/**
 * Link de conversa no WhatsApp (https://wa.me/55DDDNUMERO).
 * Mantém só os dígitos e acrescenta o código do Brasil (55) quando ausente.
 * Devolve null se o telefone não tiver dígitos suficientes (DDD + número).
 */
export function linkWhatsApp(telefone: string): string | null {
  const digitos = telefone.replace(/\D/g, '');
  if (digitos.length < 10) {
    return null;
  }
  const comPais = digitos.startsWith('55') && digitos.length >= 12 ? digitos : `55${digitos}`;
  return `https://wa.me/${comPais}`;
}
