package com.ufcprevisoes.sources;

import com.ufcprevisoes.entities.CardSegment;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;

/** Luta como vem da fonte. A = canto vermelho (ordem 1 na ESPN). */
public record SourceFight(
        String externalId,
        String fighterAId,
        String fighterAName,
        String fighterBId,
        String fighterBName,
        String weightClass,
        int scheduledRounds,
        int boutOrder,
        CardSegment cardSegment,
        EventStatus status,
        Winner winner,
        FightMethod method,
        Integer endRound,
        Integer endClockSeconds,
        Double oddsProbabilityA) {
}
