package com.ufcprevisoes.prediction;

import java.util.List;

/** Dados do lutador usados pelo modelo (independente de JPA, fácil de testar). */
public record FighterInput(
        String name,
        Integer age,
        Integer reachCm,
        int wins,
        int losses,
        int draws,
        int koWins,
        int koLosses,
        int subWins,
        int subLosses,
        int fightsWithStats,
        Double sigStrikesLandedPerFight,
        Double sigStrikeAccuracy,
        Double takedownsPerFight,
        Double subAttemptsPerFight,
        /** Resultados das últimas lutas, do mais recente: W, L, D ou NC. */
        List<String> recentResults) {

    public int totalFights() {
        return wins + losses + draws;
    }

    public int decisionWins() {
        return Math.max(0, wins - koWins - subWins);
    }

    public int decisionLosses() {
        return Math.max(0, losses - koLosses - subLosses);
    }

    public String surname() {
        String[] parts = name.trim().split("\\s+");
        return parts[parts.length - 1];
    }
}
