import '@mantine/core/styles.css';
import '@mantine/notifications/styles.css';

import { MantineProvider } from '@mantine/core';
import { Notifications } from '@mantine/notifications';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router';
import { App } from './App';
import { AtendenteProvider } from './contexto/AtendenteContexto';
import { tema } from './estilos/tema';

/** Cache das consultas à API (TanStack Query). */
const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: 1, refetchOnWindowFocus: true },
  },
});

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <MantineProvider theme={tema}>
      <Notifications position="top-right" />
      <QueryClientProvider client={queryClient}>
        <AtendenteProvider>
          <BrowserRouter>
            <App />
          </BrowserRouter>
        </AtendenteProvider>
      </QueryClientProvider>
    </MantineProvider>
  </StrictMode>,
);
