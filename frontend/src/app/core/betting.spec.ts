import { describe, expect, it } from 'vitest';
import { fight } from '../testing/fixtures';
import {
  BetItem,
  bestPicks,
  combinedChance,
  hasSameFightBets,
  summaryRows,
  toBet,
  toggleBet,
} from './betting';

const bet = (fightId: number, market: string, code: string, probability = 50): BetItem => ({
  fightId,
  market,
  marketLabel: market,
  code,
  label: code,
  probability,
  side: 'N',
});

describe('cupom', () => {
  it('adiciona, substitui no mesmo mercado e remove ao clicar de novo', () => {
    let items = toggleBet([], bet(1, 'WINNER', 'A'));
    expect(items).toHaveLength(1);

    items = toggleBet(items, bet(1, 'WINNER', 'B'));
    expect(items).toHaveLength(1);
    expect(items[0].code).toBe('B');

    items = toggleBet(items, bet(1, 'DECISION', 'NO'));
    expect(items).toHaveLength(2);

    items = toggleBet(items, bet(1, 'WINNER', 'B'));
    expect(items.map((x) => x.market)).toEqual(['DECISION']);
  });

  it('calcula a chance combinada e avisa quando há apostas da mesma luta', () => {
    const items = [bet(1, 'WINNER', 'A', 50), bet(2, 'WINNER', 'A', 80)];
    expect(combinedChance(items)).toBeCloseTo(40);
    expect(hasSameFightBets(items)).toBe(false);
    expect(hasSameFightBets([...items, bet(2, 'DECISION', 'NO', 60)])).toBe(true);
    expect(combinedChance([])).toBe(100);
  });

  it('monta o item a partir da luta, do mercado e da opção', () => {
    const f = fight(1, 60, 80);
    const m = f.prediction!.markets[0];
    expect(toBet(f, m, m.options[0])).toEqual({
      fightId: 1,
      market: 'WINNER',
      marketLabel: 'Vencedor',
      code: 'A',
      label: 'A',
      probability: 60,
      side: 'A',
    });
  });
});

describe('resumo da luta', () => {
  it('pega a melhor linha de total e marca a mais segura fora de método e round', () => {
    const rows = summaryRows(fight(1, 60, 80).prediction!.markets);

    expect(rows.map((r) => r.title)).toEqual([
      'Vencedor',
      'Método de vitória',
      'Total de rounds',
      'Vai para a decisão?',
      'Round da vitória',
    ]);
    const total = rows[2];
    expect(total.market.key).toBe('TOTAL_1_5');
    expect(total.option.label).toBe('Over 1,5');
    expect(rows.filter((r) => r.safest).map((r) => r.title)).toEqual(['Total de rounds']);
  });
});

describe('melhores escolhas', () => {
  const fights = [fight(1, 60, 80), fight(2, 85, 70), fight(3, 55, 60)];

  it('"Todos" mostra só a opção mais segura de cada luta com 75% ou mais', () => {
    const { safe, closest } = bestPicks(fights, 'todos');

    expect(safe.map((p) => [p.fight.id, p.market.key, p.option.code])).toEqual([
      [2, 'WINNER', 'A'],
      [1, 'TOTAL_1_5', 'OVER'],
    ]);
    expect(closest).toEqual([]);
  });

  it('não repete "Vai para a decisão" do mercado "Como a luta termina"', () => {
    const { safe } = bestPicks([fight(1, 55, 60, 90)], 'method');
    expect(safe.some((p) => p.market.key === 'HOW_ENDS' && p.option.code === 'DEC')).toBe(false);
  });

  it('sem opção no critério, mostra as 3 mais próximas', () => {
    const { safe, closest } = bestPicks(fights, 'round');

    expect(safe).toEqual([]);
    expect(closest).toHaveLength(3);
    expect(closest.every((p) => p.market.key === 'ROUND')).toBe(true);
  });

  it('ignora lutas canceladas, encerradas ou sem previsão', () => {
    const done = { ...fight(4, 95, 95), status: 'COMPLETED' as const };
    const none = { ...fight(5, 95, 95), prediction: null };
    expect(bestPicks([done, none], 'todos')).toEqual({ safe: [], closest: [] });
  });
});
