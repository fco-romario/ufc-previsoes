package com.ufcprevisoes.prediction;

import org.springframework.stereotype.Component;

/**
 * Modelo de previsão v1 (ADR 0004): regressão logística com pesos definidos à mão,
 * misturada com as odds quando existem.
 */
@Component
public class PredictionModel {

    public static final String VERSION = "v1";

    static final double ODDS_WEIGHT = 0.65;
    /** Prioris do UFC para o jeito de vencer: nocaute, finalização, decisão. */
    static final double PRIOR_KO = 0.32, PRIOR_SUB = 0.19, PRIOR_DEC = 0.49;
    private static final double PRIOR_STRENGTH = 3;

    public ModelOutput predict(FighterInput a, FighterInput b, String weightClass, int rounds, Double oddsProbabilityA) {
        double statsA = statsProbability(a, b);
        double pA = oddsProbabilityA == null ? statsA : ODDS_WEIGHT * oddsProbabilityA + (1 - ODDS_WEIGHT) * statsA;

        double[] methodA = methodShares(a, b, weightClass);
        double[] methodB = methodShares(b, a, weightClass);
        double pa = pA * 100;
        double pb = 100 - pa;
        return new ModelOutput(
                pa * methodA[0], pa * methodA[1], pa * methodA[2],
                pb * methodB[0], pb * methodB[1], pb * methodB[2],
                finishShares(weightClass, rounds),
                oddsProbabilityA != null,
                statsA,
                oddsProbabilityA);
    }

    /** Chance (0–1) de A vencer só pelas estatísticas. */
    double statsProbability(FighterInput a, FighterInput b) {
        double s = 0;
        s += 2.0 * (winRate(a) - winRate(b));
        s += 0.6 * (form(a) - form(b));
        if (a.age() != null && b.age() != null) {
            s += 0.3 * (b.age() - a.age()) / 5.0;
        }
        if (a.reachCm() != null && b.reachCm() != null) {
            s += 0.15 * (a.reachCm() - b.reachCm()) / 10.0;
        }
        s += 1.0 * (koLossRate(b) - koLossRate(a));
        s += 1.5 * (koWinRate(a) * koLossRate(b) - koWinRate(b) * koLossRate(a));
        s += 1.5 * (subWinRate(a) * subLossRate(b) - subWinRate(b) * subLossRate(a));
        if (a.sigStrikesLandedPerFight() != null && b.sigStrikesLandedPerFight() != null) {
            s += 0.3 * (a.sigStrikesLandedPerFight() - b.sigStrikesLandedPerFight()) / 20.0;
        }
        if (a.sigStrikeAccuracy() != null && b.sigStrikeAccuracy() != null) {
            s += 1.0 * (a.sigStrikeAccuracy() - b.sigStrikeAccuracy()) / 100.0;
        }
        if (a.takedownsPerFight() != null && b.takedownsPerFight() != null) {
            s += 0.15 * (a.takedownsPerFight() - b.takedownsPerFight());
        }
        s += 0.3 * (Math.log(a.totalFights() + 1) - Math.log(b.totalFights() + 1));
        double p = 1 / (1 + Math.exp(-s));
        return Math.min(0.92, Math.max(0.08, p));
    }

    /** Frações [KO, SUB, DEC] de como {@code winner} vence {@code loser}: 60% pelo vencedor, 40% pelo perdedor. */
    double[] methodShares(FighterInput winner, FighterInput loser, String weightClass) {
        double own = winner.wins() + PRIOR_STRENGTH;
        double ownKo = (winner.koWins() + PRIOR_STRENGTH * PRIOR_KO) / own;
        double ownSub = (winner.subWins() + PRIOR_STRENGTH * PRIOR_SUB) / own;
        double ownDec = (winner.decisionWins() + PRIOR_STRENGTH * PRIOR_DEC) / own;

        double opp = loser.losses() + PRIOR_STRENGTH;
        double oppKo = (loser.koLosses() + PRIOR_STRENGTH * PRIOR_KO) / opp;
        double oppSub = (loser.subLosses() + PRIOR_STRENGTH * PRIOR_SUB) / opp;
        double oppDec = (loser.decisionLosses() + PRIOR_STRENGTH * PRIOR_DEC) / opp;

        double ko = (0.6 * ownKo + 0.4 * oppKo) * koFactor(weightClass);
        double sub = 0.6 * ownSub + 0.4 * oppSub;
        double dec = 0.6 * ownDec + 0.4 * oppDec;
        double total = ko + sub + dec;
        return new double[] {ko / total, sub / total, dec / total};
    }

    /** Distribuição do round de término, entre as lutas que terminam antes do tempo. */
    double[] finishShares(String weightClass, int rounds) {
        double[] base = rounds >= 5 ? new double[] {0.38, 0.25, 0.17, 0.12, 0.08} : new double[] {0.48, 0.30, 0.22};
        double factor = isHeavy(weightClass) ? 1.15 : isLight(weightClass) ? 0.9 : 1.0;
        base[0] *= factor;
        double sum = 0;
        for (double v : base) {
            sum += v;
        }
        for (int i = 0; i < base.length; i++) {
            base[i] /= sum;
        }
        return base;
    }

    static double winRate(FighterInput f) {
        return (f.wins() + 2.0) / (f.wins() + f.losses() + 4.0);
    }

    static double form(FighterInput f) {
        if (f.recentResults() == null || f.recentResults().isEmpty()) {
            return 0;
        }
        int score = 0;
        int n = 0;
        for (String r : f.recentResults()) {
            if (n == 3) {
                break;
            }
            n++;
            if ("W".equals(r)) {
                score++;
            } else if ("L".equals(r)) {
                score--;
            }
        }
        return score / 3.0;
    }

    static double koLossRate(FighterInput f) {
        return f.koLosses() / (double) Math.max(1, f.totalFights());
    }

    static double koWinRate(FighterInput f) {
        return f.koWins() / (double) Math.max(1, f.totalFights());
    }

    static double subWinRate(FighterInput f) {
        return f.subWins() / (double) Math.max(1, f.totalFights());
    }

    static double subLossRate(FighterInput f) {
        return f.subLosses() / (double) Math.max(1, f.totalFights());
    }

    static double koFactor(String weightClass) {
        if (isHeavy(weightClass)) {
            return weightClass.toLowerCase().contains("light") ? 1.15 : 1.3;
        }
        return isLight(weightClass) ? 0.8 : 1.0;
    }

    static boolean isHeavy(String weightClass) {
        return weightClass != null && weightClass.toLowerCase().contains("heavyweight");
    }

    static boolean isLight(String weightClass) {
        if (weightClass == null) {
            return false;
        }
        String w = weightClass.toLowerCase();
        return w.contains("women") || w.contains("flyweight") || w.contains("strawweight") || w.startsWith("w ");
    }
}
