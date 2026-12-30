import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { Fight } from '../../../core/api.models';
import { BetSlipStore } from '../../../core/bet-slip.store';
import { BetItem } from '../../../core/betting';
import { fairOdds, matchup, pct } from '../../../core/format';
import { scrollToFight } from '../../../core/scroll';
import { FighterPhoto } from '../../../shared/fighter-photo/fighter-photo';

interface Group {
  fight: Fight | undefined;
  fightId: number;
  title: string;
  items: BetItem[];
}

/** Lateral direita: "Minhas apostas" (RF do protótipo). */
@Component({
  selector: 'app-bet-slip',
  imports: [FighterPhoto],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './bet-slip.html',
  // o <aside> precisa ser filho direto da grade .layout
  styles: ':host { display: contents; }',
})
export class BetSlip {
  protected readonly slip = inject(BetSlipStore);

  readonly fights = input.required<Fight[]>();

  protected readonly pct = pct;
  protected readonly fairOdds = fairOdds;
  protected readonly scrollToFight = scrollToFight;

  /** Agrupa por luta, na ordem do card. */
  protected readonly groups = computed<Group[]>(() => {
    const fights = this.fights();
    const order = (id: number) => fights.findIndex((f) => f.id === id);
    const map = new Map<number, Group>();
    for (const item of this.slip.items()) {
      let g = map.get(item.fightId);
      if (!g) {
        const fight = fights.find((f) => f.id === item.fightId);
        g = { fight, fightId: item.fightId, title: fight ? matchup(fight) : 'Luta', items: [] };
        map.set(item.fightId, g);
      }
      g.items.push(item);
    }
    return [...map.values()].sort((a, b) => order(a.fightId) - order(b.fightId));
  });

  protected toSlip(event: Event): void {
    event.preventDefault();
    document.getElementById('cupom')?.scrollIntoView({ behavior: 'smooth' });
  }

  protected readonly chanceText = computed(() => {
    const c = this.slip.chance();
    return c < 1 ? c.toFixed(1).replace('.', ',') : String(Math.round(c));
  });

  protected readonly multipleOdds = computed(() => {
    const c = this.slip.chance();
    return c > 0 ? (100 / c).toFixed(2).replace('.', ',') : '-';
  });
}
