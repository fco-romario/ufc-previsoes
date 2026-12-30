package com.ufcprevisoes.sources;

import com.ufcprevisoes.entities.EventStatus;
import java.time.Instant;
import java.util.List;

public record SourceEvent(
        String externalId,
        String name,
        Instant startsAt,
        String venue,
        EventStatus status,
        List<SourceFight> fights) {
}
