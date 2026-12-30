package com.ufcprevisoes.sources;

import java.time.Instant;

public record SourceEventRef(String externalId, String name, Instant startsAt) {
}
