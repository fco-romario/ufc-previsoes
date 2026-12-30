import { describe, expect, it } from 'vitest';
import { fight } from '../testing/fixtures';
import {
  boutLabel,
  confidence,
  dateTime,
  fairOdds,
  matchup,
  pct,
  resultText,
  weightClass,
} from './format';

describe('formatação', () => {
  it('chance, odd justa e confiança como no protótipo', () => {
    expect(pct(66.4)).toBe('66%');
    expect(fairOdds(50)).toBe('2,00');
    expect(fairOdds(0.4)).toBe('-');
    expect(confidence(65)).toBe('alta');
    expect(confidence(50)).toBe('media');
    expect(confidence(49.9)).toBe('baixa');
  });

  it('mostra a data no horário de Brasília', () => {
    expect(dateTime('2027-01-16T22:00:00Z')).toContain('16/01/2027');
    expect(dateTime('2027-01-16T22:00:00Z')).toContain('19:00');
  });

  it('traduz a categoria e a ordem da luta', () => {
    expect(weightClass('Featherweight')).toBe('Peso-pena');
    expect(weightClass("Women's Strawweight")).toBe('Peso-palha feminino');
    expect(weightClass('Openweight')).toBe('Openweight');
    expect(boutLabel(1)).toBe('Luta principal');
    expect(boutLabel(5)).toBe('Luta 5');
  });

  it('descreve o resultado e o confronto', () => {
    const f = fight(1, 50, 50);
    expect(matchup(f)).toBe('A1 x B1');
    expect(resultText(f, { winner: 'B', method: 'KO_TKO', endRound: 2, endClock: '2:42' })).toBe(
      'Lutador B1 venceu por nocaute no 2º round, 2:42.',
    );
    expect(resultText(f, { winner: 'A', method: 'DECISION', endRound: 3, endClock: '5:00' })).toBe(
      'Lutador A1 venceu por decisão dos juízes.',
    );
    expect(
      resultText(f, { winner: 'DRAW', method: 'DECISION', endRound: 3, endClock: '5:00' }),
    ).toBe('A luta terminou empatada.');
  });
});
