import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { EventSummary } from '../../core/api.models';
import { dateTime, statusLabel } from '../../core/format';

type State = 'loading' | 'ok' | 'error';

@Component({
  selector: 'app-eventos-page',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './eventos.page.html',
})
export class EventosPage implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly state = signal<State>('loading');
  protected readonly upcoming = signal<EventSummary[]>([]);
  protected readonly past = signal<EventSummary[]>([]);
  protected readonly next = computed(() => this.upcoming()[0] ?? null);
  protected readonly others = computed(() => this.upcoming().slice(1));
  protected readonly dateTime = dateTime;
  protected readonly statusLabel = statusLabel;

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.state.set('loading');
    forkJoin([this.api.events('upcoming'), this.api.events('past')]).subscribe({
      next: ([upcoming, past]) => {
        this.upcoming.set(upcoming);
        this.past.set(past);
        this.state.set('ok');
      },
      error: () => this.state.set('error'),
    });
  }
}
