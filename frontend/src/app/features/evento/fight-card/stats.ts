import { Fighter } from '../../../core/api.models';

export interface StatRow {
  label: string;
  a: string;
  b: string;
  better: 'a' | 'b' | null;
}

type Def = [
  label: string,
  get: (f: Fighter) => number | string | null,
  higherIsBetter: boolean | null,
  fmt: (v: never) => string,
];

const n = (digits: number) => (v: number) => v.toFixed(digits).replace('.', ',');

const DEFS: Def[] = [
  ['Cartel (V-D-E)', (f) => `${f.wins}-${f.losses}-${f.draws}`, null, (v: string) => v],
  ['Idade', (f) => f.age, false, (v: number) => `${v} anos`],
  ['Altura', (f) => f.heightCm, true, (v: number) => `${v} cm`],
  ['Envergadura', (f) => f.reachCm, true, (v: number) => `${v} cm`],
  ['Base', (f) => f.stance, null, (v: string) => v],
  ['Vitórias por nocaute', (f) => f.koWins, true, (v: number) => String(v)],
  ['Vitórias por finalização', (f) => f.subWins, true, (v: number) => String(v)],
  ['Vitórias por decisão', (f) => f.decisionWins, null, (v: number) => String(v)],
  ['Derrotas por nocaute', (f) => f.koLosses, false, (v: number) => String(v)],
  ['Derrotas por finalização', (f) => f.subLosses, false, (v: number) => String(v)],
  ['Golpes sig. acertados / luta', (f) => f.sigStrikesLandedPerFight, true, n(1)],
  ['Precisão de golpes', (f) => f.sigStrikeAccuracy, true, (v: number) => `${Math.round(v)}%`],
  ['Knockdowns / luta', (f) => f.knockdownsPerFight, true, n(2)],
  ['Quedas / luta', (f) => f.takedownsPerFight, true, n(2)],
  ['Precisão de quedas', (f) => f.takedownAccuracy, true, (v: number) => `${Math.round(v)}%`],
  ['Tentativas de finalização / luta', (f) => f.subAttemptsPerFight, true, n(2)],
  ['Lutas com estatística (ESPN)', (f) => f.fightsWithStats, null, (v: number) => String(v)],
];

/** Linhas da aba Estatísticas; o melhor valor fica em verde, como no protótipo. */
export function statRows(a: Fighter, b: Fighter): StatRow[] {
  return DEFS.map(([label, get, higher, fmt]) => {
    const va = get(a);
    const vb = get(b);
    const show = (v: number | string | null) =>
      v === null || v === undefined ? 'n/d' : (fmt as (x: unknown) => string)(v);
    let better: 'a' | 'b' | null = null;
    if (higher !== null && typeof va === 'number' && typeof vb === 'number' && va !== vb) {
      better = (higher ? va > vb : va < vb) ? 'a' : 'b';
    }
    return { label, a: show(va), b: show(vb), better };
  });
}
