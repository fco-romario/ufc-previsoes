package com.ufcprevisoes.sources;

import com.ufcprevisoes.entities.EventStatus;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

/** Implementação de {@link FightDataSource} com a API pública da ESPN (ADR 0003). */
@Component
public class EspnFightDataSource implements FightDataSource {

    private static final Logger log = LoggerFactory.getLogger(EspnFightDataSource.class);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);
    private static final int RECENT_FIGHTS = 3;

    private final EspnClient client;
    private final EspnProperties props;
    /** Nomes de atletas já consultados (evita repetir chamadas para adversários). */
    private final Map<String, String> athleteNames = new ConcurrentHashMap<>();

    public EspnFightDataSource(EspnClient client, EspnProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public List<SourceEventRef> upcomingEvents(Instant from, int limit) {
        JsonNode scoreboard = client.get(props.siteUrl() + "/scoreboard");
        return EspnParser.calendar(scoreboard).stream()
                .filter(r -> r.startsAt().isAfter(from.minus(1, ChronoUnit.DAYS)))
                .sorted(Comparator.comparing(SourceEventRef::startsAt))
                .limit(limit)
                .toList();
    }

    @Override
    public Optional<SourceEvent> event(String externalId, Instant approxStart) {
        String range = DAY.format(approxStart.minus(1, ChronoUnit.DAYS)) + "-" + DAY.format(approxStart.plus(1, ChronoUnit.DAYS));
        JsonNode scoreboard = client.get(props.siteUrl() + "/scoreboard?dates=" + range);
        Optional<SourceEvent> basic = EspnParser.event(scoreboard, externalId);
        if (basic.isEmpty()) {
            return Optional.empty();
        }
        SourceEvent e = basic.get();
        List<SourceFight> fights = new ArrayList<>();
        for (SourceFight f : e.fights()) {
            fights.add(enrich(externalId, f));
        }
        return Optional.of(new SourceEvent(e.externalId(), e.name(), e.startsAt(), e.venue(), e.status(), fights));
    }

    /** Ordem no card, segmento, método (lutas encerradas) e odds (lutas futuras). Falhas aqui não derrubam o evento. */
    private SourceFight enrich(String eventId, SourceFight f) {
        String base = props.coreUrl() + "/leagues/ufc/events/" + eventId + "/competitions/" + f.externalId();
        SourceFight result = f;
        try {
            result = EspnParser.applyCompetitionDetails(result, client.get(base));
            if (result.status() == EventStatus.COMPLETED) {
                result = EspnParser.applyResult(result, client.get(base + "/status"));
            } else if (result.status() == EventStatus.SCHEDULED) {
                result = EspnParser.withOdds(result, EspnParser.oddsProbabilityA(client.get(base + "/odds")).orElse(null));
            }
        } catch (SourceUnavailableException ex) {
            log.warn("Detalhes da luta {} indisponíveis: {}", f.externalId(), ex.getMessage());
        }
        return result;
    }

    @Override
    public Optional<SourceFighter> fighter(String externalId) {
        String base = props.athleteUrl() + "/" + externalId;
        JsonNode profile = client.get(base);
        if (profile.path("athlete").isMissingNode()) {
            return Optional.empty();
        }
        JsonNode stats = safeGet(base + "/stats");
        List<RecentResult> recent = new ArrayList<>();
        JsonNode overview = safeGet(base + "/overview");
        for (String[] ref : EspnParser.recentFightRefs(overview, RECENT_FIGHTS)) {
            try {
                String compUrl = props.coreUrl() + "/leagues/ufc/events/" + ref[0] + "/competitions/" + ref[1];
                JsonNode comp = client.get(compUrl);
                JsonNode status = client.get(compUrl + "/status");
                String opponent = EspnParser.opponentId(comp, externalId).map(this::athleteName).orElse("?");
                recent.add(EspnParser.recentResult(comp, status, externalId, opponent));
            } catch (SourceUnavailableException ex) {
                log.warn("Luta recente {} do atleta {} indisponível", ref[1], externalId);
            }
        }
        SourceFighter fighter = EspnParser.fighter(profile, stats, recent);
        athleteNames.put(externalId, fighter.name());
        return Optional.of(fighter);
    }

    private String athleteName(String id) {
        return athleteNames.computeIfAbsent(id, key -> {
            JsonNode a = safeGet(props.coreUrl() + "/athletes/" + key);
            String name = a.path("displayName").asString("");
            return name.isBlank() ? "?" : name;
        });
    }

    private JsonNode safeGet(String url) {
        try {
            return client.get(url);
        } catch (SourceUnavailableException ex) {
            log.warn("{}", ex.getMessage());
            return tools.jackson.databind.node.MissingNode.getInstance();
        }
    }
}
