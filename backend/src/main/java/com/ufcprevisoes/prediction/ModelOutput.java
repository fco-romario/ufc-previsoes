package com.ufcprevisoes.prediction;

/**
 * Saída do modelo: chance (0–100) de cada lutador vencer por nocaute, finalização ou decisão,
 * mais a distribuição do round de término (frações que somam 1).
 */
public record ModelOutput(
        double aKo, double aSub, double aDec,
        double bKo, double bSub, double bDec,
        double[] finishShares,
        boolean usedOdds,
        /** Chance de A só pelas estatísticas (0–1), antes de misturar com as odds. */
        double statsProbabilityA,
        /** Chance de A pelas odds (0–1) ou null. */
        Double oddsProbabilityA) {

    public double probabilityA() {
        return aKo + aSub + aDec;
    }

    public double probabilityB() {
        return bKo + bSub + bDec;
    }

    public double decision() {
        return aDec + bDec;
    }
}
