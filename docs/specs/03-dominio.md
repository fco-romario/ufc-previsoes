# 03 · Modelo de domínio

## Entidades

### Event (evento)
| Campo | Tipo | Regra |
|---|---|---|
| id | Long | gerado |
| externalId | String | id da ESPN, único |
| name | String | obrigatório |
| startsAt | Instant | início do card (primeira luta) |
| venue | String | "Arena, Cidade, Estado, País" |
| status | `SCHEDULED`, `IN_PROGRESS`, `COMPLETED`, `CANCELED` | |
| syncedAt | Instant | última sincronização |

### Fighter (lutador)
| Campo | Tipo | Regra |
|---|---|---|
| id, externalId | Long, String | externalId único (ESPN) |
| name, nickname, country, photoUrl, stance, weightClass | String | só `name` obrigatório |
| age | Integer | anos |
| heightCm, reachCm | Integer | convertidos de polegadas |
| wins, losses, draws | int | ≥ 0 |
| koWins, koLosses, subWins, subLosses | int | ≥ 0 e ≤ wins/losses |
| fightsWithStats | int | lutas com estatística na ESPN |
| sigStrikesLandedPerFight, sigStrikeAccuracy | Double | médias das lutas com estatística |
| knockdownsPerFight, takedownsPerFight, takedownAccuracy, subAttemptsPerFight | Double | idem |
| recentResults | texto JSON | até 3 últimas lutas: resultado (W/L/D/NC), adversário, método, data |
| syncedAt | Instant | |

Derivados: `decisionWins = wins − koWins − subWins`; `decisionLosses = losses − koLosses − subLosses`.

### Fight (luta)
| Campo | Tipo | Regra |
|---|---|---|
| id, externalId | Long, String | externalId único |
| event | Event | obrigatório |
| fighterA, fighterB | Fighter | A = vermelho (esquerda), B = azul (direita), na ordem da ESPN |
| weightClass | String | |
| scheduledRounds | int | 3 ou 5 |
| boutOrder | int | 1 = luta principal |
| cardSegment | `MAIN`, `PRELIMS` | |
| status | `SCHEDULED`, `IN_PROGRESS`, `COMPLETED`, `CANCELED` | |
| winner | `A`, `B`, `DRAW`, `NO_CONTEST` ou nulo | só com status `COMPLETED` |
| method | `KO_TKO`, `SUBMISSION`, `DECISION`, `OTHER` ou nulo | |
| endRound, endClockSeconds | Integer | round e segundos dentro do round |
| oddsProbabilityA | Double | chance de A pelas odds, sem margem da casa (nula se não há odds) |

### Prediction (previsão), 1 por luta
| Campo | Tipo | Regra |
|---|---|---|
| fight | Fight | único |
| aKo, aSub, aDec, bKo, bSub, bDec | double (0–100) | soma = 100 |
| finishRoundShares | texto (lista) | uma fração por round, soma = 1 |
| modelVersion | String | ex.: `v1` |
| usedOdds | boolean | |
| reasons | texto JSON | avaliação por tipo de aposta |
| generatedAt | Instant | |
| frozenAt | Instant ou nulo | preenchido quando o evento começa; depois disso a previsão é imutável |

### PredictionEvaluation (avaliação)
| Campo | Tipo | Regra |
|---|---|---|
| fight | Fight | |
| market | `WINNER`, `METHOD`, `TOTAL_1_5`, `TOTAL_2_5`, `TOTAL_3_5`, `TOTAL_4_5`, `DECISION`, `ROUND` | único por luta |
| predictedCode | String | código da opção prevista (ex.: `A_KO`, `OVER`) |
| predictedOption | String | rótulo da opção mais provável |
| probability | double | chance da opção prevista |
| hit | boolean | |

## Regras (invariantes)
1. Previsão congelada nunca é recalculada nem apagada.
2. Só lutas com previsão congelada e resultado são avaliadas.
3. Empate ou sem resultado: avaliam-se apenas `TOTAL_*` e `DECISION`.
4. Sincronização é idempotente: rodar duas vezes dá o mesmo estado.
5. Os mercados exibidos são todos derivados de `aKo..bDec` + `finishRoundShares` (mesma lógica do protótipo).

## Cálculo dos mercados (a partir da previsão)
- Vencedor: `pA = aKo + aSub + aDec`, `pB = 100 − pA`.
- Decisão: `dec = aDec + bDec`; não = `100 − dec`.
- Chance de terminar no round r: `(100 − dec) × finishRoundShares[r]`.
- Under X.5: soma dos rounds completos até X + metade do round X+1 (supõe término uniforme dentro do round). Over = 100 − under.
- Round da vitória de A no round r: `(aKo + aSub) × finishRoundShares[r]`; "A por decisão" = `aDec`.
- Odd justa = `100 / chance`.

## Avaliação de cada mercado
A opção prevista é a de maior chance no mercado. Tempo de término = `(endRound − 1) × 300 + endClockSeconds`.
Linha X.5 de total: "over" acertou se o tempo de término > `X × 300 + 150` ou se foi decisão.
