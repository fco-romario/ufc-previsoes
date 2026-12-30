package com.ufcprevisoes.dtos;

import com.ufcprevisoes.entities.EventStatus;
import java.time.Instant;

public record EventSummaryDto(
        Long id,
        String name,
        Instant startsAt,
        String venue,
        EventStatus status,
        int fightCount,
        String mainEvent) {
}
