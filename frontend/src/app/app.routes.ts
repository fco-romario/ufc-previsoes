import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'eventos' },
  {
    path: 'eventos',
    title: 'Eventos · UFC Previsões',
    loadComponent: () => import('./features/eventos/eventos.page').then((m) => m.EventosPage),
  },
  {
    path: 'eventos/:id',
    title: 'Análise do evento · UFC Previsões',
    loadComponent: () => import('./features/evento/evento.page').then((m) => m.EventoPage),
  },
  {
    path: 'desempenho',
    title: 'Desempenho · UFC Previsões',
    loadComponent: () =>
      import('./features/desempenho/desempenho.page').then((m) => m.DesempenhoPage),
  },
  { path: '**', redirectTo: 'eventos' },
];
