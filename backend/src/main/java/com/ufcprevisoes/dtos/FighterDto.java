package com.ufcprevisoes.dtos;

import java.util.List;

public record FighterDto(
        Long id,
        String name,
        String nickname,
        String country,
        String photoUrl,
        String stance,
        Integer age,
        Integer heightCm,
        Integer reachCm,
        int wins,
        int losses,
        int draws,
        int koWins,
        int subWins,
        int decisionWins,
        int koLosses,
        int subLosses,
        int fightsWithStats,
        Double sigStrikesLandedPerFight,
        Double sigStrikeAccuracy,
        Double knockdownsPerFight,
        Double takedownsPerFight,
        Double takedownAccuracy,
        Double subAttemptsPerFight,
        List<RecentResultDto> recentResults) {
}
