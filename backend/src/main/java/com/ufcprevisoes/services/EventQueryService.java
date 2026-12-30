package com.ufcprevisoes.services;

import com.ufcprevisoes.dtos.EvaluationDto;
import com.ufcprevisoes.dtos.EventDetailDto;
import com.ufcprevisoes.dtos.EventSummaryDto;
import com.ufcprevisoes.dtos.FightDto;
import com.ufcprevisoes.dtos.ResultDto;
import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.Prediction;
import com.ufcprevisoes.entities.PredictionEvaluation;
import com.ufcprevisoes.exceptions.InvalidParameterException;
import com.ufcprevisoes.exceptions.NotFoundException;
import com.ufcprevisoes.mappers.FighterMapper;
import com.ufcprevisoes.repositories.EventRepository;
import com.ufcprevisoes.repositories.FightRepository;
import com.ufcprevisoes.repositories.PredictionEvaluationRepository;
import com.ufcprevisoes.repositories.PredictionRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Leitura de eventos para a API (RF-07, RF-11). */
@Service
@Transactional(readOnly = true)
public class EventQueryService {

    private final EventRepository events;
    private final FightRepository fights;
    private final PredictionRepository predictions;
    private final PredictionEvaluationRepository evaluations;
    private final PredictionService predictionService;
    private final FighterMapper fighterMapper;

    public EventQueryService(EventRepository events, FightRepository fights, PredictionRepository predictions,
                             PredictionEvaluationRepository evaluations, PredictionService predictionService,
                             FighterMapper fighterMapper) {
        this.events = events;
        this.fights = fights;
        this.predictions = predictions;
        this.evaluations = evaluations;
        this.predictionService = predictionService;
        this.fighterMapper = fighterMapper;
    }

    public List<EventSummaryDto> list(String scope) {
        List<Event> list = switch (scope == null ? "upcoming" : scope) {
            case "upcoming" -> events.findByStatusInOrderByStartsAtAsc(List.of(EventStatus.SCHEDULED, EventStatus.IN_PROGRESS));
            case "past" -> events.findByStatusOrderByStartsAtDesc(EventStatus.COMPLETED);
            default -> throw new InvalidParameterException("O parâmetro 'scope' aceita apenas 'upcoming' ou 'past'.");
        };
        return list.stream().map(e -> summary(e, activeFights(e))).toList();
    }

    public EventDetailDto detail(Long id) {
        Event e = events.findById(id).orElseThrow(() -> new NotFoundException("Evento " + id + " não encontrado."));
        List<Fight> active = activeFights(e);
        Map<Long, Prediction> predictionByFight = predictions.findByFightIn(active).stream()
                .collect(Collectors.toMap(p -> p.getFight().getId(), Function.identity()));
        Map<Long, List<PredictionEvaluation>> evaluationsByFight = evaluations.findByFightIn(active).stream()
                .collect(Collectors.groupingBy(ev -> ev.getFight().getId()));
        List<FightDto> fightDtos = active.stream().map(f -> toDto(f, predictionByFight.get(f.getId()),
                evaluationsByFight.getOrDefault(f.getId(), List.of()))).toList();
        EventSummaryDto s = summary(e, active);
        return new EventDetailDto(s.id(), s.name(), s.startsAt(), s.venue(), s.status(), s.fightCount(), s.mainEvent(),
                e.getSyncedAt(), fightDtos);
    }

    private List<Fight> activeFights(Event e) {
        return fights.findByEventOrderByBoutOrderAsc(e).stream().filter(f -> f.getStatus() != EventStatus.CANCELED).toList();
    }

    private EventSummaryDto summary(Event e, List<Fight> active) {
        String main = active.isEmpty() ? null
                : active.get(0).getFighterA().getName() + " x " + active.get(0).getFighterB().getName();
        return new EventSummaryDto(e.getId(), e.getName(), e.getStartsAt(), e.getVenue(), e.getStatus(), active.size(), main);
    }

    private FightDto toDto(Fight f, Prediction p, List<PredictionEvaluation> evs) {
        ResultDto result = f.getWinner() == null ? null
                : new ResultDto(f.getWinner(), f.getMethod(), f.getEndRound(), clock(f.getEndClockSeconds()));
        return new FightDto(f.getId(), f.getWeightClass(), f.getScheduledRounds(), f.getBoutOrder(), f.getCardSegment(),
                f.getStatus(), fighterMapper.toDto(f.getFighterA()), fighterMapper.toDto(f.getFighterB()), result,
                p == null ? null : predictionService.toDto(p, f),
                evs.stream().map(ev -> new EvaluationDto(ev.getMarket().name(), ev.getPredictedCode(),
                        ev.getPredictedOption(), ev.getProbability(), ev.isHit())).toList());
    }

    private static String clock(Integer seconds) {
        return seconds == null ? null : String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
