import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { Evaluation, Fight, Market } from '../../core/api.models';
import { top } from '../../core/betting';
import { fairOdds, pct } from '../../core/format';
import { BetButton } from '../bet-button/bet-button';

/** Tabela de opções de um mercado: barra, chance, odd justa e botão de apostar. */
@Component({
  selector: 'app-options-table',
  imports: [BetButton],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './options-table.html',
})
export class OptionsTable {
  readonly fight = input.required<Fight>();
  readonly market = input.required<Market>();
  /** Escala da barra: 100 = proporção real; 0 = relativa à maior opção. */
  readonly scale = input(100);
  readonly evaluation = input<Evaluation | undefined>(undefined);
  readonly bettable = input(true);

  protected readonly pct = pct;
  protected readonly fairOdds = fairOdds;
  protected readonly topCode = computed(() => top(this.market()).code);
  private readonly max = computed(
    () => this.scale() || Math.max(...this.market().options.map((o) => o.probability)),
  );

  protected width(p: number): number {
    return Math.max(2, (p / this.max()) * 100);
  }
}
