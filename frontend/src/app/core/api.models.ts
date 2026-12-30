// Tipos do contrato da API (docs/specs/04-api.yaml).

export type EventStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELED';
export type CardSegment = 'MAIN' | 'PRELIMS';
export type Winner = 'A' | 'B' | 'DRAW' | 'NO_CONTEST';
export type FightMethod = 'KO_TKO' | 'SUBMISSION' | 'DECISION' | 'OTHER';
export type Side = 'A' | 'B' | 'N';

export interface EventSummary {
  id: number;
  name: string;
  startsAt: string;
  venue: string | null;
  status: EventStatus;
  fightCount: number;
  mainEvent: string | null;
}

export interface EventDetail extends EventSummary {
  syncedAt: string | null;
  fights: Fight[];
}

export interface RecentResult {
  result: 'W' | 'L' | 'D' | 'NC' | string;
  opponent: string | null;
  method: string | null;
  date: string | null;
}

export interface Fighter {
  id: number;
  name: string;
  nickname: string | null;
  country: string | null;
  photoUrl: string | null;
  stance: string | null;
  age: number | null;
  heightCm: number | null;
  reachCm: number | null;
  wins: number;
  losses: number;
  draws: number;
  koWins: number;
  subWins: number;
  decisionWins: number;
  koLosses: number;
  subLosses: number;
  fightsWithStats: number;
  sigStrikesLandedPerFight: number | null;
  sigStrikeAccuracy: number | null;
  knockdownsPerFight: number | null;
  takedownsPerFight: number | null;
  takedownAccuracy: number | null;
  subAttemptsPerFight: number | null;
  recentResults: RecentResult[];
}

export interface FightResult {
  winner: Winner;
  method: FightMethod | null;
  endRound: number | null;
  endClock: string | null;
}

export interface MarketOption {
  code: string;
  label: string;
  probability: number;
  fairOdds: number | null;
  side: Side;
}

export type MarketGroup = 'winner' | 'method' | 'rounds' | 'decision' | 'round';

export interface Market {
  key: string;
  group: MarketGroup;
  label: string;
  options: MarketOption[];
}

export interface Prediction {
  modelVersion: string;
  frozen: boolean;
  frozenAt: string | null;
  generatedAt: string;
  usedOdds: boolean;
  markets: Market[];
  reasons: Partial<Record<MarketGroup, string[]>>;
}

export interface Evaluation {
  market: string;
  predictedCode: string;
  predictedOption: string;
  probability: number;
  hit: boolean;
}

export interface Fight {
  id: number;
  weightClass: string | null;
  scheduledRounds: number;
  boutOrder: number;
  cardSegment: CardSegment;
  status: EventStatus;
  fighterA: Fighter;
  fighterB: Fighter;
  result: FightResult | null;
  prediction: Prediction | null;
  evaluations: Evaluation[];
}

export interface MarketPerformance {
  market: string;
  label: string;
  evaluated: number;
  hits: number;
  hitRate: number | null;
}

export interface Performance {
  evaluatedFights: number;
  markets: MarketPerformance[];
}
