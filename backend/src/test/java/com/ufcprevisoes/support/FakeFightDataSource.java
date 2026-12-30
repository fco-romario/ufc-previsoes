package com.ufcprevisoes.support;

import com.ufcprevisoes.entities.CardSegment;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;
import com.ufcprevisoes.sources.FightDataSource;
import com.ufcprevisoes.sources.RecentResult;
import com.ufcprevisoes.sources.SourceEvent;
import com.ufcprevisoes.sources.SourceEventRef;
import com.ufcprevisoes.sources.SourceFight;
import com.ufcprevisoes.sources.SourceFighter;
import com.ufcprevisoes.sources.SourceUnavailableException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Fonte de dados em memória para os testes de integração (sem rede). */
public class FakeFightDataSource implements FightDataSource {

    public static final Instant START = Instant.parse("2027-01-16T22:00:00Z");

    public boolean failing;
    public EventStatus eventStatus = EventStatus.SCHEDULED;
    public List<SourceFight> fights = new ArrayList<>(defaultFights());
    public int fighterCalls;

    public static List<SourceFight> defaultFights() {
        return List.of(
                fight("f1", "a1", "Yair Rodriguez", "b1", "Steve Garcia", 5, 1, EventStatus.SCHEDULED, null, null, null, null),
                fight("f2", "a2", "Daniel Rodriguez", "b2", "Roberto Soldic", 3, 2, EventStatus.SCHEDULED, null, null, null, null));
    }

    public static SourceFight fight(String id, String a, String an, String b, String bn, int rounds, int order,
                                    EventStatus status, Winner w, FightMethod m, Integer round, Integer clock) {
        return new SourceFight(id, a, an, b, bn, "Featherweight", rounds, order, CardSegment.MAIN, status, w, m, round, clock,
                order == 1 ? 0.45 : null);
    }

    @Override
    public List<SourceEventRef> upcomingEvents(Instant from, int limit) {
        check();
        return List.of(new SourceEventRef("e1", "UFC Fight Night: Rodriguez vs. Garcia", START));
    }

    @Override
    public Optional<SourceEvent> event(String externalId, Instant approxStart) {
        check();
        if (!"e1".equals(externalId)) {
            return Optional.empty();
        }
        return Optional.of(new SourceEvent("e1", "UFC Fight Night: Rodriguez vs. Garcia", START,
                "American Airlines Center, Dallas, TX, USA", eventStatus, List.copyOf(fights)));
    }

    @Override
    public Optional<SourceFighter> fighter(String externalId) {
        check();
        fighterCalls++;
        boolean strong = externalId.startsWith("b");
        return Optional.of(new SourceFighter(externalId, name(externalId), null, "USA", null, "Orthodox", "Featherweight",
                30, 178, strong ? 190 : 180, strong ? 20 : 12, strong ? 4 : 8, 0, strong ? 15 : 4, 2, 1, 3,
                8, 40.0, 50.0, 0.3, 1.0, 40.0, 0.3, List.of(new RecentResult(strong ? "W" : "L", "X", "KO/TKO", "2026-08-01"))));
    }

    private String name(String id) {
        for (SourceFight f : fights) {
            if (f.fighterAId().equals(id)) {
                return f.fighterAName();
            }
            if (f.fighterBId().equals(id)) {
                return f.fighterBName();
            }
        }
        return id;
    }

    private void check() {
        if (failing) {
            throw new SourceUnavailableException("ESPN fora do ar (simulado)", null);
        }
    }
}
