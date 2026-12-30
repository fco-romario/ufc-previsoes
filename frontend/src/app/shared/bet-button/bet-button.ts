import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { Fight, Market, MarketOption } from '../../core/api.models';
import { BetSlipStore } from '../../core/bet-slip.store';
import { toBet } from '../../core/betting';

/** "+ Apostar" / "✓ Na lista": adiciona ou retira a opção do cupom. */
@Component({
  selector: 'app-bet-button',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <button
      type="button"
      class="apostar"
      [class.ativo]="active()"
      [attr.aria-pressed]="active()"
      (click)="toggle()"
    >
      {{ active() ? '✓ Na lista' : '+ Apostar' }}
    </button>
  `,
})
export class BetButton {
  private readonly slip = inject(BetSlipStore);

  readonly fight = input.required<Fight>();
  readonly market = input.required<Market>();
  readonly option = input.required<MarketOption>();

  protected readonly active = computed(() =>
    this.slip.selected(this.fight().id, this.market().key, this.option().code),
  );

  protected toggle(): void {
    this.slip.toggle(toBet(this.fight(), this.market(), this.option()));
  }
}
