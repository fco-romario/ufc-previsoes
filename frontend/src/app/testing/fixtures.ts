import { Fight, Fighter, Market } from '../core/api.models';

export function fighter(name: string, id = 1): Fighter {
  return {
    id,
    name,
    nickname: null,
    country: 'USA',
    photoUrl: null,
    stance: 'Orthodox',
    age: 30,
    heightCm: 180,
    reachCm: 183,
    wins: 10,
    losses: 2,
    draws: 0,
    koWins: 5,
    subWins: 2,
    decisionWins: 3,
    koLosses: 1,
    subLosses: 0,
    fightsWithStats: 5,
    sigStrikesLandedPerFight: 40,
    sigStrikeAccuracy: 48,
    knockdownsPerFight: 0.4,
    takedownsPerFight: 1,
    takedownAccuracy: 40,
    subAttemptsPerFight: 0.2,
    recentResults: [],
  };
}

const opt = (code: string, label: string, probability: number, side: 'A' | 'B' | 'N' = 'N') => ({
  code,
  label,
  probability,
  fairOdds: Math.round(10000 / probability) / 100,
  side,
});

/** Mercados de uma luta de 3 rounds; pA = chance do lutador A, over15 = chance de Over 1,5. */
export function markets(pA: number, over15: number, dec = 40): Market[] {
  return [
    {
      key: 'WINNER',
      group: 'winner',
      label: 'Vencedor',
      options: [opt('A', 'A', pA, 'A'), opt('B', 'B', 100 - pA, 'B')],
    },
    {
      key: 'METHOD',
      group: 'method',
      label: 'Método de vitória',
      options: [
        opt('A_KO', 'A por nocaute', pA - dec / 2, 'A'),
        opt('A_DEC', 'A por decisão', dec / 2, 'A'),
        opt('B_DEC', 'B por decisão', 100 - pA, 'B'),
      ],
    },
    {
      key: 'HOW_ENDS',
      group: 'method',
      label: 'Como a luta termina',
      options: [opt('KO', 'Termina por nocaute', 100 - dec), opt('DEC', 'Vai para a decisão', dec)],
    },
    {
      key: 'TOTAL_1_5',
      group: 'rounds',
      label: 'Total de rounds 1,5',
      options: [opt('OVER', 'Over 1,5', over15), opt('UNDER', 'Under 1,5', 100 - over15)],
    },
    {
      key: 'TOTAL_2_5',
      group: 'rounds',
      label: 'Total de rounds 2,5',
      options: [opt('OVER', 'Over 2,5', 55), opt('UNDER', 'Under 2,5', 45)],
    },
    {
      key: 'DECISION',
      group: 'decision',
      label: 'Vai para a decisão?',
      options: [opt('YES', 'Sim', dec), opt('NO', 'Não', 100 - dec)],
    },
    {
      key: 'ROUND',
      group: 'round',
      label: 'Round da vitória',
      options: [opt('A_R1', 'A no 1º round', 30, 'A'), opt('B_DEC', 'B por decisão', 20, 'B')],
    },
  ];
}

export function fight(id: number, pA: number, over15: number, dec = 40): Fight {
  return {
    id,
    weightClass: 'Lightweight',
    scheduledRounds: 3,
    boutOrder: id,
    cardSegment: 'MAIN',
    status: 'SCHEDULED',
    fighterA: fighter(`Lutador A${id}`, id * 10),
    fighterB: fighter(`Lutador B${id}`, id * 10 + 1),
    result: null,
    prediction: {
      modelVersion: 'v1',
      frozen: false,
      frozenAt: null,
      generatedAt: '2027-01-10T12:00:00Z',
      usedOdds: false,
      markets: markets(pA, over15, dec),
      reasons: { winner: ['motivo'] },
    },
    evaluations: [],
  };
}
