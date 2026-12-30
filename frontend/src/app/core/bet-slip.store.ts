import { Injectable, computed, signal } from '@angular/core';
import { BetItem, combinedChance, hasSameFightBets, isSelected, toggleBet } from './betting';

/** Cupom "Minhas apostas": um por evento, salvo no navegador (localStorage). */
@Injectable({ providedIn: 'root' })
export class BetSlipStore {
  private readonly eventId = signal<number | null>(null);
  private readonly _items = signal<BetItem[]>([]);

  readonly items = this._items.asReadonly();
  readonly count = computed(() => this._items().length);
  readonly chance = computed(() => combinedChance(this._items()));
  readonly sameFightWarning = computed(() => hasSameFightBets(this._items()));

  static storageKey(eventId: number): string {
    return `ufc-previsoes:apostas:${eventId}`;
  }

  load(eventId: number): void {
    this.eventId.set(eventId);
    let items: BetItem[] = [];
    try {
      const raw = localStorage.getItem(BetSlipStore.storageKey(eventId));
      const parsed: unknown = raw ? JSON.parse(raw) : [];
      items = Array.isArray(parsed) ? (parsed as BetItem[]) : [];
    } catch {
      items = [];
    }
    this._items.set(items);
  }

  toggle(item: BetItem): void {
    this.save(toggleBet(this._items(), item));
  }

  remove(item: BetItem): void {
    this.save(this._items().filter((x) => x !== item));
  }

  clear(): void {
    this.save([]);
  }

  selected(fightId: number, market: string, code: string): boolean {
    return isSelected(this._items(), fightId, market, code);
  }

  private save(items: BetItem[]): void {
    this._items.set(items);
    const id = this.eventId();
    if (id === null) return;
    try {
      localStorage.setItem(BetSlipStore.storageKey(id), JSON.stringify(items));
    } catch {
      // armazenamento cheio ou bloqueado: o cupom continua funcionando na sessão
    }
  }
}
