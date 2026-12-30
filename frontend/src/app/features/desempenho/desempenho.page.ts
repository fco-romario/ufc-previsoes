import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { Performance } from '../../core/api.models';

type State = { kind: 'loading' } | { kind: 'ok'; data: Performance } | { kind: 'error' };

@Component({
  selector: 'app-desempenho-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './desempenho.page.html',
})
export class DesempenhoPage implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly state = signal<State>({ kind: 'loading' });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.state.set({ kind: 'loading' });
    this.api.performance().subscribe({
      next: (data) => this.state.set({ kind: 'ok', data }),
      error: () => this.state.set({ kind: 'error' }),
    });
  }

  protected rate(r: number | null): string {
    return r === null ? '-' : `${r.toFixed(1).replace('.', ',')}%`;
  }
}
