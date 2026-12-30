// Lógica do resumo, do cupom e das melhores escolhas. Sem DOM: testada em betting.spec.ts.
import { Fight, Market, MarketGroup, MarketOption, Side } from './api.models';

/** Uma escolha do cupom. Só uma opção por mercado de cada luta. */
export interface BetItem {
  fightId: number;
  market: string;
  marketLabel: string;
  code: string;
  label: string;
  probability: number;
  side: Side;
}

export function toBet(fight: Fight, market: Market, o: MarketOption): BetItem {
  return {
    fightId: fight.id,
    market: market.key,
    marketLabel: market.label,
    code: o.code,
    label: o.label,
    probability: o.probability,
    side: o.side,
  };
}

const sameMarket = (x: BetItem, y: BetItem) => x.fightId === y.fightId && x.market === y.market;

/** Clicar na mesma opção remove; outra opção do mesmo mercado substitui. */
export function toggleBet(items: BetItem[], item: BetItem): BetItem[] {
  const current = items.find((x) => sameMarket(x, item));
  const rest = items.filter((x) => !sameMarket(x, item));
  return current && current.code === item.code ? rest : [...rest, item];
}

export function isSelected(
  items: BetItem[],
  fightId: number,
  market: string,
  code: string,
): boolean {
  return items.some((x) => x.fightId === fightId && x.market === market && x.code === code);
}

/** Chance de acertar todas, tratando as apostas como independentes. */
export function combinedChance(items: BetItem[]): number {
  return items.reduce((acc, x) => (acc * x.probability) / 100, 1) * 100;
}

export function hasSameFightBets(items: BetItem[]): boolean {
  return new Set(items.map((x) => x.fightId)).size < items.length;
}

export const top = (m: Market): MarketOption =>
  m.options.reduce((best, o) => (o.probability > best.probability ? o : best));

export interface SummaryRow {
  title: string;
  market: Market;
  option: MarketOption;
  safest: boolean;
}

/** Opção mais provável de cada tipo de aposta; "mais segura" entre vencedor, total de rounds e decisão. */
export function summaryRows(markets: Market[]): SummaryRow[] {
  const byKey = (k: string) => markets.find((m) => m.key === k);
  const rows: Omit<SummaryRow, 'safest'>[] = [];
  const add = (title: string, m: Market | undefined) => {
    if (m) rows.push({ title, market: m, option: top(m) });
  };
  add('Vencedor', byKey('WINNER'));
  add('Método de vitória', byKey('METHOD'));
  const totals = markets.filter((m) => m.group === 'rounds');
  if (totals.length) {
    const best = totals.reduce((b, m) => (top(m).probability > top(b).probability ? m : b));
    add('Total de rounds', best);
  }
  add('Vai para a decisão?', byKey('DECISION'));
  add('Round da vitória', byKey('ROUND'));
  const candidates = rows.filter((r) => r.market.key !== 'METHOD' && r.market.key !== 'ROUND');
  const safest = candidates.length
    ? candidates.reduce((b, r) => (r.option.probability > b.option.probability ? r : b))
    : undefined;
  return rows.map((r) => ({ ...r, safest: r === safest }));
}

// ------------------------------------------------------------ melhores escolhas

export const CRITERION = 75;

export type PickFilter = 'todos' | MarketGroup;

export const PICK_FILTERS: { key: PickFilter; label: string }[] = [
  { key: 'todos', label: 'Todos' },
  { key: 'winner', label: 'Vencedor' },
  { key: 'method', label: 'Método' },
  { key: 'rounds', label: 'Total de rounds' },
  { key: 'decision', label: 'Decisão' },
  { key: 'round', label: 'Round da vitória' },
];

export interface Pick {
  fight: Fight;
  market: Market;
  option: MarketOption;
}

export interface BestPicks {
  safe: Pick[];
  /** Preenchido só quando nenhuma opção atinge o critério. */
  closest: Pick[];
}

function bestPerKey(picks: Pick[], perType: boolean): Pick[] {
  const map = new Map<string, Pick>();
  for (const p of picks) {
    const k = perType ? `${p.fight.id}|${p.market.group}` : String(p.fight.id);
    const cur = map.get(k);
    if (!cur || p.option.probability > cur.option.probability) map.set(k, p);
  }
  return [...map.values()].sort((a, b) => b.option.probability - a.option.probability);
}

export function bestPicks(fights: Fight[], filter: PickFilter): BestPicks {
  const all: Pick[] = [];
  for (const fight of fights) {
    if (fight.status !== 'SCHEDULED' || !fight.prediction) continue;
    for (const market of fight.prediction.markets) {
      for (const option of market.options) {
        // "Como a luta termina: vai para a decisão" repete "Vai para a decisão? Sim".
        if (market.key === 'HOW_ENDS' && option.code === 'DEC') continue;
        if (filter === 'todos' || market.group === filter) all.push({ fight, market, option });
      }
    }
  }
  const safe = bestPerKey(
    all.filter((p) => p.option.probability >= CRITERION),
    filter !== 'todos',
  );
  return { safe, closest: safe.length ? [] : bestPerKey(all, true).slice(0, 3) };
}
