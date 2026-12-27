import { createTheme, type MantineColorsTuple } from '@mantine/core';

/**
 * Paleta baseada no logotipo da loja: azul-céu (cor principal), laranja (destaques e avisos)
 * e azul-marinho (menu lateral). Cada cor do Mantine tem 10 tons, do mais claro (0) ao mais escuro (9).
 */
const azul: MantineColorsTuple = [
  '#e3f6fd', '#ccebf9', '#9bd6f3', '#66c0ed', '#3eade8',
  '#25a2e5', '#119ae4', '#0086cb', '#0077b6', '#0067a1',
];

const laranja: MantineColorsTuple = [
  '#fff2e5', '#ffe3cc', '#fdc69a', '#fba663', '#f98a36',
  '#f87919', '#f8700a', '#dd5e00', '#c55200', '#ab4400',
];

const marinho: MantineColorsTuple = [
  '#eef2f7', '#dce3ec', '#b6c4d6', '#8ea3c0', '#6c87ad',
  '#5675a2', '#4a6b9e', '#3b598a', '#30507c', '#1c2b3d',
];

export const tema = createTheme({
  primaryColor: 'azul',
  primaryShade: 6,
  colors: { azul, laranja, marinho },
  defaultRadius: 'md',
  fontFamily: 'Segoe UI, system-ui, -apple-system, Roboto, Arial, sans-serif',
  headings: { fontWeight: '800' },
});
