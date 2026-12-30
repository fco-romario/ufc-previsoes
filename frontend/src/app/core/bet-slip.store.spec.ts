import { TestBed } from '@angular/core/testing';
import { beforeEach, describe, expect, it } from 'vitest';
import { BetSlipStore } from './bet-slip.store';
import { BetItem } from './betting';

const item: BetItem = {
  fightId: 7,
  market: 'WINNER',
  marketLabel: 'Vencedor',
  code: 'A',
  label: 'Lutador A',
  probability: 70,
  side: 'A',
};

describe('BetSlipStore', () => {
  let store: BetSlipStore;

  beforeEach(() => {
    localStorage.clear();
    store = TestBed.inject(BetSlipStore);
  });

  it('salva no navegador por evento', () => {
    store.load(1);
    store.toggle(item);

    expect(store.count()).toBe(1);
    expect(store.selected(7, 'WINNER', 'A')).toBe(true);
    expect(JSON.parse(localStorage.getItem(BetSlipStore.storageKey(1))!)).toEqual([item]);

    store.load(2);
    expect(store.count()).toBe(0);

    store.load(1);
    expect(store.items()).toEqual([item]);
  });

  it('remove e limpa', () => {
    store.load(1);
    store.toggle(item);
    store.toggle({ ...item, market: 'DECISION', code: 'NO' });
    store.remove(store.items()[0]);
    expect(store.items().map((x) => x.market)).toEqual(['DECISION']);

    store.clear();
    expect(store.count()).toBe(0);
    expect(localStorage.getItem(BetSlipStore.storageKey(1))).toBe('[]');
  });

  it('ignora dado corrompido no navegador', () => {
    localStorage.setItem(BetSlipStore.storageKey(3), '{quebrado');
    store.load(3);
    expect(store.items()).toEqual([]);
  });
});
