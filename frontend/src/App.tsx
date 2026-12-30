import { AppShell, Group, NavLink, Stack, Text } from '@mantine/core';
import { IconBox, IconPhoneCall, IconShoppingCart, IconUserCog, IconUsers } from '@tabler/icons-react';
import { Link, Route, Routes, useLocation } from 'react-router';
import { Logotipo } from './componentes/Logotipo';
import { SeletorAtendente } from './componentes/SeletorAtendente';
import classes from './estilos/layout.module.css';
import { Clientes } from './paginas/Clientes';
import { ContatosDoDia } from './paginas/ContatosDoDia';
import { EmConstrucao } from './paginas/EmConstrucao';
import { FichaCliente } from './paginas/FichaCliente';
import { Produtos } from './paginas/Produtos';
import { RegistrarCompra } from './paginas/RegistrarCompra';

const MENU = [
  { caminho: '/', rotulo: 'Contatos do dia', icone: IconPhoneCall },
  { caminho: '/clientes', rotulo: 'Clientes', icone: IconUsers },
  { caminho: '/compras/nova', rotulo: 'Registrar compra', icone: IconShoppingCart },
  { caminho: '/produtos', rotulo: 'Produtos', icone: IconBox },
  { caminho: '/funcionarios', rotulo: 'Funcionários', icone: IconUserCog },
];

/** Indica se o item do menu corresponde à rota atual. */
function estaAtivo(caminho: string, rotaAtual: string): boolean {
  return caminho === '/' ? rotaAtual === '/' : rotaAtual.startsWith(caminho);
}

/** Estrutura da aplicação: menu lateral escuro, barra superior e área das páginas. */
export function App() {
  const { pathname } = useLocation();

  return (
    <AppShell
      layout="alt"
      header={{ height: 60 }}
      navbar={{ width: 210, breakpoint: 'xs' }}
      padding="md"
    >
      <AppShell.Header className={classes.cabecalho}>
        <Group h="100%" px="md" justify="flex-end" gap="sm">
          <Text size="sm" c="dimmed" fw={600}>
            Atendente:
          </Text>
          <SeletorAtendente />
        </Group>
      </AppShell.Header>

      <AppShell.Navbar className={classes.menu} p="sm">
        <AppShell.Section className={classes.logo}>
          <Logotipo />
        </AppShell.Section>

        <AppShell.Section grow>
          {MENU.map(({ caminho, rotulo, icone: Icone }) => (
            <NavLink
              key={caminho}
              component={Link}
              to={caminho}
              label={rotulo}
              leftSection={<Icone size={20} stroke={1.6} />}
              active={estaAtivo(caminho, pathname)}
              variant="filled"
              color="azul"
              className={classes.link}
            />
          ))}
        </AppShell.Section>

        <AppShell.Section className={classes.rodapeMenu}>
          <Stack gap={0} align="center">
            <Text size="xs" fw={700} c="gray.4">
              Pet Shop CRM
            </Text>
            <Text size="xs">Relacionamento com clientes</Text>
          </Stack>
        </AppShell.Section>
      </AppShell.Navbar>

      <AppShell.Main className={classes.principal}>
        <Routes>
          <Route path="/" element={<ContatosDoDia />} />
          <Route path="/clientes" element={<Clientes />} />
          <Route path="/clientes/:id" element={<FichaCliente />} />
          <Route path="/compras/nova" element={<RegistrarCompra />} />
          <Route path="/produtos" element={<Produtos />} />
          <Route path="/funcionarios" element={<EmConstrucao titulo="Funcionários" icone={IconUserCog} />} />
          <Route path="*" element={<EmConstrucao titulo="Página não encontrada" icone={IconBox} />} />
        </Routes>
      </AppShell.Main>
    </AppShell>
  );
}
