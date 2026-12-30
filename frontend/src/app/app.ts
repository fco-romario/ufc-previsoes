import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <nav class="topo">
      <a class="marca" routerLink="/eventos">UFC Previsões</a>
      <a routerLink="/eventos" routerLinkActive="ativo">Eventos</a>
      <a routerLink="/desempenho" routerLinkActive="ativo">Desempenho</a>
    </nav>
    <router-outlet />
  `,
})
export class App {}
