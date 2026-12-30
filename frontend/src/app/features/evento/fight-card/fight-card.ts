import { NgTemplateOutlet } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { Evaluation, Fight, Fighter, Market, MarketGroup } from '../../../core/api.models';
import { summaryRows, top } from '../../../core/betting';
import {
  Confidence,
  boutLabel,
  confidence,
  confidenceLabel,
  fairOdds,
  pct,
  record,
  resultText,
  shortDate,
  shortDateTime,
  weightClass,
} from '../../../core/format';
import { BetButton } from '../../../shared/bet-button/bet-button';
import { FighterPhoto } from '../../../shared/fighter-photo/fighter-photo';
import { OptionsTable } from '../../../shared/options-table/options-table';
import { StatRow, statRows } from './stats';

type Tab = MarketGroup | 'stats';

const TABS: { key: Tab; label: string }[] = [
  { key: 'winner', label: 'Vencedor' },
  { key: 'method', label: 'Método de vitória' },
  { key: 'rounds', label: 'Total de rounds' },
  { key: 'decision', label: 'Vai para a decisão?' },
  { key: 'round', label: 'Round da vitória' },
  { key: 'stats', label: 'Estatísticas' },
];

@Component({
  selector: 'app-fight-card',
  imports: [FighterPhoto, OptionsTable, BetButton, NgTemplateOutlet],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './fight-card.html',
})
export class FightCard {
  readonly fight = input.required<Fight>();

  protected readonly tabs = TABS;
  protected readonly tab = signal<Tab>('winner');
  protected readonly pct = pct;
  protected readonly fairOdds = fairOdds;
  protected readonly record = record;
  protected readonly shortDate = shortDate;
  protected readonly shortDateTime = shortDateTime;
  protected readonly confidenceLabel = confidenceLabel;

  protected readonly header = computed(() => ({
    weight: weightClass(this.fight().weightClass),
    order: boutLabel(this.fight().boutOrder),
  }));
  protected readonly bettable = computed(() => this.fight().status === 'SCHEDULED');
  protected readonly markets = computed(() => this.fight().prediction?.markets ?? []);
  protected readonly summary = computed(() => summaryRows(this.markets()));
  protected readonly result = computed(() => {
    const f = this.fight();
    return f.result ? resultText(f, f.result) : null;
  });
  protected readonly stats = computed<StatRow[]>(() =>
    statRows(this.fight().fighterA, this.fight().fighterB),
  );

  protected market(key: string): Market | undefined {
    return this.markets().find((m) => m.key === key);
  }

  protected group(g: MarketGroup): Market[] {
    return this.markets().filter((m) => m.group === g);
  }

  protected evaluation(key: string): Evaluation | undefined {
    return this.fight().evaluations.find((e) => e.market === key);
  }

  protected reasons(g: MarketGroup): string[] {
    return this.fight().prediction?.reasons[g] ?? [];
  }

  /** Confiança do mercado = chance da opção mais provável (a melhor entre as linhas, no total de rounds). */
  protected conf(markets: (Market | undefined)[]): Confidence {
    const ps = markets.filter((m): m is Market => !!m).map((m) => top(m).probability);
    return confidence(ps.length ? Math.max(...ps) : 0);
  }

  protected lineLabel(m: Market): string {
    return m.label.replace('Total de rounds ', '');
  }

  /** "Over 1,5 = passa do 2º round, 2:30." */
  protected lineRound(m: Market): number {
    return Number(m.key.split('_')[1]) + 1;
  }

  protected subtitle(f: Fighter): string {
    const parts = [record(f)];
    if (f.nickname) parts.push(`“${f.nickname}”`);
    if (f.country) parts.push(f.country);
    return parts.join(' · ');
  }

  protected resultClass(r: string): string {
    return r === 'W' ? 'V' : r === 'L' ? 'D' : r === 'D' ? 'E' : 'X';
  }

  protected resultLetter(r: string): string {
    return r === 'W' ? 'V' : r === 'L' ? 'D' : r === 'D' ? 'E' : '?';
  }
}
