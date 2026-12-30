package com.ufcprevisoes.sources;

import java.util.List;

public record SourceFighter(
        String externalId,
        String name,
        String nickname,
        String country,
        String photoUrl,
        String stance,
        String weightClass,
        Integer age,
        Integer heightCm,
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
        Double knockdownsPerFight,
        Double takedownsPerFight,
        Double takedownAccuracy,
        Double subAttemptsPerFight,
        List<RecentResult> recentResults) {
}
