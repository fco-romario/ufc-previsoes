import { NgTemplateOutlet } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { Fight } from '../../../core/api.models';
import { CRITERION, PICK_FILTERS, PickFilter, bestPicks } from '../../../core/betting';
import { fairOdds, matchup, pct } from '../../../core/format';
import { scrollToFight } from '../../../core/scroll';
import { BetButton } from '../../../shared/bet-button/bet-button';
import { FighterPhoto } from '../../../shared/fighter-photo/fighter-photo';

/** Lateral esquerda: só as opções com 75% ou mais, filtráveis por tipo. */
@Component({
  selector: 'app-best-picks',
  imports: [BetButton, FighterPhoto, NgTemplateOutlet],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './best-picks.html',
  styles: ':host { display: contents; }',
})
export class BestPicks {
  readonly fights = input.required<Fight[]>();

  protected readonly filters = PICK_FILTERS;
  protected readonly criterion = CRITERION;
  protected readonly filter = signal<PickFilter>('todos');
  protected readonly picks = computed(() => bestPicks(this.fights(), this.filter()));
  protected readonly pct = pct;
  protected readonly fairOdds = fairOdds;
  protected readonly matchup = matchup;
  protected readonly scrollToFight = scrollToFight;
}
