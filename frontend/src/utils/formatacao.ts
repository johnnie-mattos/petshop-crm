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

/** Valor monetário em reais: 1234.5 → "R$ 1.234,50". */
export function formatarMoeda(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

/** Instante ISO → "20/11/2026 17:32", no horário local. */
export function formatarDataHora(instante: string): string {
  return new Date(instante).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

/** "00000000001" → "000.000.000-01". */
export function formatarCpf(cpf: string): string {
  return cpf.replace(/^(\d{3})(\d{3})(\d{3})(\d{2})$/, '$1.$2.$3-$4');
}

/** Data de hoje no formato AAAA-MM-DD (horário local). */
export function hojeIso(): string {
  const hoje = new Date();
  const mes = String(hoje.getMonth() + 1).padStart(2, '0');
  const dia = String(hoje.getDate()).padStart(2, '0');
  return `${hoje.getFullYear()}-${mes}-${dia}`;
}

/** Texto vazio ou só com espaços vira null (campos opcionais da API). */
export function textoOuNulo(valor: string): string | null {
  const limpo = valor.trim();
  return limpo === '' ? null : limpo;
}

/** Instante atual no formato de campos datetime-local (AAAA-MM-DDTHH:MM), no horário local. */
export function agoraParaCampo(): string {
  const agora = new Date();
  const hora = String(agora.getHours()).padStart(2, '0');
  const minuto = String(agora.getMinutes()).padStart(2, '0');
  return `${hojeIso()}T${hora}:${minuto}`;
}

/** Valores preenchidos, sem repetição e em ordem alfabética (sugestões de campos de texto livre). */
export function valoresDistintos(valores: (string | null)[]): string[] {
  const preenchidos = valores.filter((valor): valor is string => Boolean(valor));
  return [...new Set(preenchidos)].sort((a, b) => a.localeCompare(b, 'pt-BR'));
}

/** Texto em minúsculas e sem acentos, para comparação em buscas: "Ração" → "racao". */
export function normalizarBusca(texto: string): string {
  return texto
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .trim();
}
