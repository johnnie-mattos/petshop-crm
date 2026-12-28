import type { Produto } from '../api/tipos';

/** Valor de um campo numérico: número, ou texto enquanto está vazio ou incompleto. */
export type ValorDigitado = number | string;

/** Item em edição na tela de registro de compra. */
export interface ItemEmEdicao {
  produto: Produto;
  quantidade: ValorDigitado;
  valorUnitario: ValorDigitado;
  desconto: ValorDigitado;
}

/** Converte o valor de um campo numérico; campo vazio vira null. */
export function numeroOuNulo(valor: ValorDigitado): number | null {
  if (valor === '') {
    return null;
  }
  const numero = Number(valor);
  return Number.isFinite(numero) ? numero : null;
}

/** Preço aplicado ao item: o digitado ou, na ausência dele, o de referência do produto. */
export function precoDoItem(item: ItemEmEdicao): number | null {
  return numeroOuNulo(item.valorUnitario) ?? item.produto.preco;
}

/**
 * Valor bruto do item em milésimos de centavo. As contas usam números inteiros porque
 * decimais em JavaScript são aproximados (0.1 + 0.2 resulta em 0.30000000000000004).
 */
function brutoEmMilesimos(quantidade: number, preco: number): number {
  return Math.round(quantidade * 1000) * Math.round(preco * 100);
}

/**
 * quantidade × valor unitário − desconto, arredondado para centavos como no backend
 * (ItemDaCompra.subtotal). Null enquanto faltar quantidade ou preço.
 */
export function subtotalDoItem(item: ItemEmEdicao): number | null {
  const quantidade = numeroOuNulo(item.quantidade);
  const preco = precoDoItem(item);
  if (quantidade === null || preco === null) {
    return null;
  }
  const desconto = numeroOuNulo(item.desconto) ?? 0;
  const liquido = brutoEmMilesimos(quantidade, preco) - Math.round(desconto * 100) * 1000;
  return Math.round(liquido / 1000) / 100;
}

/** Soma dos subtotais já calculáveis. */
export function totalDosItens(itens: ItemEmEdicao[]): number {
  const centavos = itens.reduce((soma, item) => soma + Math.round((subtotalDoItem(item) ?? 0) * 100), 0);
  return centavos / 100;
}

/** Mensagens de erro de cada campo do item; null quando o campo é válido. */
export function errosDoItem(item: ItemEmEdicao) {
  const quantidade = numeroOuNulo(item.quantidade);
  const preco = precoDoItem(item);
  const desconto = numeroOuNulo(item.desconto) ?? 0;
  const descontoExcedente =
    quantidade !== null &&
    preco !== null &&
    Math.round(desconto * 100) * 1000 > brutoEmMilesimos(quantidade, preco);

  return {
    quantidade: quantidade !== null && quantidade > 0 ? null : 'Informe',
    valorUnitario: preco !== null ? null : 'Informe o valor',
    desconto: descontoExcedente ? 'Maior que o valor' : null,
  };
}

export function itemValido(item: ItemEmEdicao): boolean {
  return Object.values(errosDoItem(item)).every((erro) => erro === null);
}
