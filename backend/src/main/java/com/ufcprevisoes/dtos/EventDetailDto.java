package com.ufcprevisoes.dtos;

import com.ufcprevisoes.entities.EventStatus;
import java.time.Instant;
import java.util.List;

public record EventDetailDto(
        Long id,
        String name,
        Instant startsAt,
        String venue,
        EventStatus status,
        int fightCount,
        String mainEvent,
        Instant syncedAt,
        List<FightDto> fights) {
}
