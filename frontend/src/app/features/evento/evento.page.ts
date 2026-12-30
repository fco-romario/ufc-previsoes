import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  inject,
  input,
  numberAttribute,
  signal,
  untracked,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { EventDetail, Fight } from '../../core/api.models';
import { BetSlipStore } from '../../core/bet-slip.store';
import { dateTime, matchup, shortDateTime, statusLabel } from '../../core/format';
import { scrollToFight } from '../../core/scroll';
import { BestPicks } from './best-picks/best-picks';
import { BetSlip } from './bet-slip/bet-slip';
import { FightCard } from './fight-card/fight-card';

type State =
  | { kind: 'loading' }
  | { kind: 'ok'; event: EventDetail }
  | { kind: 'not-found' }
  | { kind: 'error' };

interface Section {
  title: string;
  fights: Fight[];
}

@Component({
  selector: 'app-evento-page',
  imports: [RouterLink, FightCard, BetSlip, BestPicks],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './evento.page.html',
})
export class EventoPage {
  private readonly api = inject(ApiService);
  private readonly slip = inject(BetSlipStore);
  private sub?: Subscription;

  /** Vem da rota /eventos/:id. */
  readonly id = input.required({ transform: numberAttribute });

  protected readonly state = signal<State>({ kind: 'loading' });
  protected readonly event = computed(() => {
    const s = this.state();
    return s.kind === 'ok' ? s.event : null;
  });
  protected readonly sections = computed<Section[]>(() => {
    const fights = this.event()?.fights ?? [];
    return [
      { title: 'Card principal', fights: fights.filter((f) => f.cardSegment === 'MAIN') },
      { title: 'Preliminares', fights: fights.filter((f) => f.cardSegment === 'PRELIMS') },
    ].filter((s) => s.fights.length);
  });

  protected readonly dateTime = dateTime;
  protected readonly shortDateTime = shortDateTime;
  protected readonly matchup = matchup;
  protected readonly statusLabel = statusLabel;
  protected readonly scrollToFight = scrollToFight;

  constructor() {
    effect((onCleanup) => {
      const id = this.id();
      untracked(() => this.load(id));
      onCleanup(() => this.sub?.unsubscribe());
    });
  }

  protected load(id: number): void {
    this.slip.load(id);
    this.state.set({ kind: 'loading' });
    this.sub?.unsubscribe();
    this.sub = this.api.event(id).subscribe({
      next: (event) => this.state.set({ kind: 'ok', event }),
      error: (e: HttpErrorResponse) =>
        this.state.set(
          e.status === 404 || e.status === 400 ? { kind: 'not-found' } : { kind: 'error' },
        ),
    });
  }
}
