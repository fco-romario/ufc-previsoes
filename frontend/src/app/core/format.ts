// Formatação compartilhada, igual ao protótipo (docs/referencia/prototipo-ufc-dallas-2027.html).
import { EventStatus, Fight, FightResult, Fighter } from './api.models';

const TZ = 'America/Sao_Paulo';

export const pct = (p: number): string => `${Math.round(p)}%`;

/** Odd justa = 100 / chance. Sem odd para chance até 0,5%. */
export function fairOdds(p: number): string {
  return p <= 0.5 ? '-' : (100 / p).toFixed(2).replace('.', ',');
}

export type Confidence = 'alta' | 'media' | 'baixa';

export function confidence(p: number): Confidence {
  if (p >= 65) return 'alta';
  if (p >= 50) return 'media';
  return 'baixa';
}

export const confidenceLabel: Record<Confidence, string> = {
  alta: 'confiança alta',
  media: 'confiança média',
  baixa: 'confiança baixa',
};

export const surname = (name: string): string => name.trim().split(/\s+/).slice(-1)[0];

export const initials = (name: string): string =>
  name
    .trim()
    .split(/\s+/)
    .map((p) => p[0])
    .slice(0, 2)
    .join('');

/** "Rodriguez x Garcia"; usa o nome completo quando os sobrenomes são iguais. */
export function matchup(f: Fight): string {
  const a = surname(f.fighterA.name);
  const b = surname(f.fighterB.name);
  return a === b ? `${f.fighterA.name} x ${f.fighterB.name}` : `${a} x ${b}`;
}

export const record = (f: Fighter): string => `${f.wins}-${f.losses}-${f.draws}`;

export function dateTime(iso: string): string {
  return new Intl.DateTimeFormat('pt-BR', {
    timeZone: TZ,
    weekday: 'long',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(iso));
}

export function shortDateTime(iso: string): string {
  return new Intl.DateTimeFormat('pt-BR', {
    timeZone: TZ,
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(iso));
}

export function shortDate(iso: string | null): string {
  if (!iso) return '';
  const [y, m, d] = iso.slice(0, 10).split('-');
  return `${d}/${m}/${y.slice(2)}`;
}

const WEIGHT: Record<string, string> = {
  strawweight: 'Peso-palha',
  flyweight: 'Peso-mosca',
  bantamweight: 'Peso-galo',
  featherweight: 'Peso-pena',
  lightweight: 'Peso-leve',
  welterweight: 'Peso-meio-médio',
  middleweight: 'Peso-médio',
  'light heavyweight': 'Peso-meio-pesado',
  heavyweight: 'Peso-pesado',
  catchweight: 'Peso casado',
};

export function weightClass(w: string | null): string {
  if (!w) return 'Categoria a definir';
  const lower = w.toLowerCase();
  const women = lower.startsWith("women's ");
  const base = lower.replace("women's ", '').trim();
  const pt = WEIGHT[base] ?? w;
  return women ? `${pt} feminino` : pt;
}

export function boutLabel(order: number): string {
  if (order === 1) return 'Luta principal';
  if (order === 2) return 'Luta coprincipal';
  return `Luta ${order}`;
}

export const statusLabel: Record<EventStatus, string> = {
  SCHEDULED: 'Agendado',
  IN_PROGRESS: 'Em andamento',
  COMPLETED: 'Encerrado',
  CANCELED: 'Cancelado',
};

/** "Garcia venceu por nocaute no 2º round, 2:42". */
export function resultText(f: Fight, r: FightResult): string {
  if (r.winner === 'DRAW') return 'A luta terminou empatada.';
  if (r.winner === 'NO_CONTEST') return 'Luta sem resultado (no contest).';
  const name = r.winner === 'A' ? f.fighterA.name : f.fighterB.name;
  const when = r.endRound ? ` no ${r.endRound}º round${r.endClock ? `, ${r.endClock}` : ''}` : '';
  switch (r.method) {
    case 'KO_TKO':
      return `${name} venceu por nocaute${when}.`;
    case 'SUBMISSION':
      return `${name} venceu por finalização${when}.`;
    case 'DECISION':
      return `${name} venceu por decisão dos juízes.`;
    default:
      return `${name} venceu${when}.`;
  }
}
