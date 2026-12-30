package com.ufcprevisoes.dtos;

import com.ufcprevisoes.entities.CardSegment;
import com.ufcprevisoes.entities.EventStatus;
import java.util.List;

public record FightDto(
        Long id,
        String weightClass,
        int scheduledRounds,
        int boutOrder,
        CardSegment cardSegment,
        EventStatus status,
        FighterDto fighterA,
        FighterDto fighterB,
        ResultDto result,
        PredictionDto prediction,
        List<EvaluationDto> evaluations) {
}
