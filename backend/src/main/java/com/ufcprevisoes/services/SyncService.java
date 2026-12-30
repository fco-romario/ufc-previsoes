package com.ufcprevisoes.services;

import com.ufcprevisoes.config.SyncProperties;
import com.ufcprevisoes.dtos.SyncSummaryDto;
import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.Fighter;
import com.ufcprevisoes.mappers.FighterMapper;
import com.ufcprevisoes.repositories.EventRepository;
import com.ufcprevisoes.repositories.FightRepository;
import com.ufcprevisoes.repositories.FighterRepository;
import com.ufcprevisoes.repositories.PredictionRepository;
import com.ufcprevisoes.sources.FightDataSource;
import com.ufcprevisoes.sources.SourceEvent;
import com.ufcprevisoes.sources.SourceEventRef;
import com.ufcprevisoes.sources.SourceFight;
import com.ufcprevisoes.sources.SourceFighter;
import com.ufcprevisoes.sources.SourceUnavailableException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Sincroniza calendário, card, lutadores, previsões, congelamento e resultados (RF-01 a RF-06).
 * As chamadas à fonte acontecem fora da transação; a gravação de cada evento é uma transação.
 */
@Service
public class SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncService.class);
    /** Dados de lutador mais velhos que isso são buscados de novo antes de um evento futuro. */
    private static final Duration FIGHTER_MAX_AGE = Duration.ofHours(12);

    private final FightDataSource source;
    private final EventRepository events;
    private final FighterRepository fighters;
    private final FightRepository fights;
    private final PredictionRepository predictions;
    private final PredictionService predictionService;
    private final EvaluationService evaluationService;
    private final FighterMapper fighterMapper;
    private final TransactionTemplate tx;
    private final SyncProperties props;
    private final Clock clock;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public SyncService(FightDataSource source, EventRepository events, FighterRepository fighters, FightRepository fights,
                       PredictionRepository predictions, PredictionService predictionService,
                       EvaluationService evaluationService, FighterMapper fighterMapper, TransactionTemplate tx,
                       SyncProperties props, Clock clock) {
        this.source = source;
        this.events = events;
        this.fighters = fighters;
        this.fights = fights;
        this.predictions = predictions;
        this.predictionService = predictionService;
        this.evaluationService = evaluationService;
        this.fighterMapper = fighterMapper;
        this.tx = tx;
        this.props = props;
        this.clock = clock;
    }

    /** Contadores do resumo da sincronização. */
    private static final class Counter {
        final Set<String> events = new HashSet<>();
        int fights;
        int fighters;
        int predictions;
        int results;
        int frozen;

        SyncSummaryDto toDto() {
            return new SyncSummaryDto(events.size(), fights, fighters, predictions, results, frozen);
        }
    }

    /** Calendário + cada próximo evento + resultados dos eventos em andamento. */
    public SyncSummaryDto syncAll() {
        return runExclusive(c -> {
            Instant now = clock.instant();
            List<SourceEventRef> refs = source.upcomingEvents(now, props.upcomingEvents());
            for (SourceEventRef ref : refs) {
                syncEventSafely(ref.externalId(), ref.startsAt(), c);
            }
            syncStarted(c);
        });
    }

    /** Só os eventos que já começaram e não terminaram: congela previsões e registra resultados. */
    public SyncSummaryDto syncResults() {
        return runExclusive(this::syncStarted);
    }

    private SyncSummaryDto runExclusive(java.util.function.Consumer<Counter> work) {
        if (!running.compareAndSet(false, true)) {
            log.info("Sincronização já em andamento; chamada ignorada.");
            return new SyncSummaryDto(0, 0, 0, 0, 0, 0);
        }
        try {
            Counter c = new Counter();
            work.accept(c);
            log.info("Sincronização concluída: {}", c.toDto());
            return c.toDto();
        } finally {
            running.set(false);
        }
    }

    private void syncStarted(Counter c) {
        Instant now = clock.instant();
        List<Event> started = events.findByStatusInAndStartsAtBefore(
                List.of(EventStatus.SCHEDULED, EventStatus.IN_PROGRESS), now);
        for (Event e : started) {
            if (!c.events.contains(e.getExternalId())) {
                syncEventSafely(e.getExternalId(), e.getStartsAt(), c);
            }
        }
    }

    private void syncEventSafely(String externalId, Instant approxStart, Counter c) {
        try {
            syncEvent(externalId, approxStart, c);
        } catch (SourceUnavailableException e) {
            log.warn("Evento {} não sincronizado: {}", externalId, e.getMessage());
        }
    }

    void syncEvent(String externalId, Instant approxStart, Counter c) {
        Optional<SourceEvent> found = source.event(externalId, approxStart);
        if (found.isEmpty()) {
            log.warn("Evento {} não encontrado na fonte.", externalId);
            return;
        }
        SourceEvent se = found.get();
        Instant now = clock.instant();
        boolean upcoming = se.status() == EventStatus.SCHEDULED && se.startsAt() != null && now.isBefore(se.startsAt());

        Map<String, SourceFighter> fetched = new HashMap<>();
        for (SourceFight sf : se.fights()) {
            for (String id : List.of(sf.fighterAId(), sf.fighterBId())) {
                if (fetched.containsKey(id)) {
                    continue;
                }
                Optional<Fighter> existing = fighters.findByExternalId(id);
                boolean stale = existing.map(f -> f.getSyncedAt() == null
                        || f.getSyncedAt().isBefore(now.minus(FIGHTER_MAX_AGE))).orElse(true);
                if (existing.isEmpty() || (upcoming && stale)) {
                    try {
                        source.fighter(id).ifPresent(f -> fetched.put(id, f));
                    } catch (SourceUnavailableException e) {
                        log.warn("Lutador {} indisponível: {}", id, e.getMessage());
                    }
                }
            }
        }
        tx.executeWithoutResult(status -> persist(se, fetched, now, c));
    }

    private void persist(SourceEvent se, Map<String, SourceFighter> fetched, Instant now, Counter c) {
        Event e = events.findByExternalId(se.externalId()).orElseGet(() -> new Event(se.externalId()));
        e.setName(se.name());
        if (se.startsAt() != null) {
            e.setStartsAt(se.startsAt());
        }
        e.setVenue(se.venue());
        e.setStatus(se.status());
        e.setSyncedAt(now);
        events.save(e);
        c.events.add(se.externalId());

        boolean started = !now.isBefore(e.getStartsAt()) || se.status() != EventStatus.SCHEDULED;
        Set<String> seen = new HashSet<>();
        for (SourceFight sf : se.fights()) {
            Fighter a = upsertFighter(sf.fighterAId(), sf.fighterAName(), fetched, now, c);
            Fighter b = upsertFighter(sf.fighterBId(), sf.fighterBName(), fetched, now, c);
            Fight f = fights.findByExternalId(sf.externalId()).orElseGet(() -> new Fight(sf.externalId(), e));
            boolean wasCompleted = f.getStatus() == EventStatus.COMPLETED && f.getWinner() != null;
            f.setFighterA(a);
            f.setFighterB(b);
            f.setWeightClass(sf.weightClass());
            f.setScheduledRounds(sf.scheduledRounds());
            f.setBoutOrder(sf.boutOrder());
            f.setCardSegment(sf.cardSegment());
            f.setStatus(sf.status());
            if (!started && sf.oddsProbabilityA() != null) {
                f.setOddsProbabilityA(sf.oddsProbabilityA());
            }
            if (sf.status() == EventStatus.COMPLETED && sf.winner() != null) {
                f.setWinner(sf.winner());
                f.setMethod(sf.method());
                f.setEndRound(sf.endRound());
                f.setEndClockSeconds(sf.endClockSeconds());
                if (!wasCompleted) {
                    c.results++;
                }
            }
            fights.save(f);
            seen.add(sf.externalId());
            c.fights++;
        }

        List<Fight> eventFights = fights.findByEventOrderByBoutOrderAsc(e);
        if (!started) {
            for (Fight f : eventFights) {
                if (!seen.contains(f.getExternalId())) {
                    f.setStatus(EventStatus.CANCELED);
                    fights.save(f);
                }
            }
        }

        if (started) {
            c.frozen += predictionService.freeze(eventFights, now);
        } else {
            for (Fight f : eventFights) {
                if (f.getStatus() == EventStatus.SCHEDULED && predictionService.refresh(f, now)) {
                    c.predictions++;
                }
            }
        }

        for (Fight f : eventFights) {
            if (f.getStatus() == EventStatus.COMPLETED) {
                predictions.findByFight(f).ifPresent(p -> evaluationService.evaluate(f, p));
            }
        }

        List<Fight> active = eventFights.stream().filter(f -> f.getStatus() != EventStatus.CANCELED).toList();
        if (!active.isEmpty() && active.stream().allMatch(f -> f.getStatus() == EventStatus.COMPLETED)) {
            e.setStatus(EventStatus.COMPLETED);
            events.save(e);
        }
    }

    private Fighter upsertFighter(String id, String name, Map<String, SourceFighter> fetched, Instant now, Counter c) {
        Fighter f = fighters.findByExternalId(id).orElseGet(() -> new Fighter(id));
        SourceFighter data = fetched.get(id);
        if (data != null) {
            fighterMapper.apply(data, f, now);
            c.fighters++;
        } else if (f.getName() == null) {
            f.setName(name);
        }
        return fighters.save(f);
    }
}
