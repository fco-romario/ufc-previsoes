package com.ufcprevisoes.services;

import com.ufcprevisoes.dtos.MarketPerformanceDto;
import com.ufcprevisoes.dtos.PerformanceDto;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Market;
import com.ufcprevisoes.entities.Prediction;
import com.ufcprevisoes.entities.PredictionEvaluation;
import com.ufcprevisoes.entities.Winner;
import com.ufcprevisoes.prediction.MarketView;
import com.ufcprevisoes.prediction.OptionView;
import com.ufcprevisoes.repositories.PredictionEvaluationRepository;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Compara a previsão congelada com o resultado (RF-06) e calcula a taxa de acerto (RF-10). */
@Service
public class EvaluationService {

    private final PredictionEvaluationRepository evaluations;
    private final PredictionService predictionService;

    public EvaluationService(PredictionEvaluationRepository evaluations, PredictionService predictionService) {
        this.evaluations = evaluations;
        this.predictionService = predictionService;
    }

    /** Avalia a luta se ela terminou e tem previsão congelada. Retorna as avaliações gravadas (vazio se nada a fazer). */
    public List<PredictionEvaluation> evaluate(Fight fight, Prediction prediction) {
        if (prediction == null || !prediction.isFrozen() || fight.getStatus() != EventStatus.COMPLETED
                || fight.getWinner() == null || evaluations.existsByFight(fight)) {
            return List.of();
        }
        List<PredictionEvaluation> saved = new ArrayList<>();
        for (MarketView m : predictionService.markets(prediction, fight)) {
            Market market = marketOf(m.key());
            if (market == null) {
                continue;
            }
            String actual = actualCode(m.key(), fight);
            if (actual == null) {
                continue;
            }
            OptionView top = m.top();
            saved.add(evaluations.save(new PredictionEvaluation(fight, market, top.code(), top.label(), top.probability(),
                    top.code().equals(actual))));
        }
        return saved;
    }

    /**
     * Código da opção que aconteceu de fato, ou null se o mercado não pode ser avaliado
     * (empate ou sem resultado nos mercados de vencedor; método "outro"; dados faltando).
     */
    static String actualCode(String marketKey, Fight f) {
        Winner w = f.getWinner();
        FightMethod method = f.getMethod();
        boolean decided = w == Winner.A || w == Winner.B;
        if (marketKey.startsWith("TOTAL_")) {
            double line = Double.parseDouble(marketKey.substring(6).replace('_', '.'));
            if (method == FightMethod.DECISION) {
                return "OVER";
            }
            Integer elapsed = f.elapsedSeconds();
            if (elapsed == null) {
                return null;
            }
            return elapsed > Math.floor(line) * 300 + 150 ? "OVER" : "UNDER";
        }
        switch (marketKey) {
            case "DECISION":
                return method == null ? null : method == FightMethod.DECISION ? "YES" : "NO";
            case "WINNER":
                return decided ? w.name() : null;
            case "METHOD":
                return decided && method != null && method != FightMethod.OTHER ? w.name() + "_" + shortMethod(method) : null;
            case "ROUND":
                if (!decided || method == null || method == FightMethod.OTHER) {
                    return null;
                }
                if (method == FightMethod.DECISION) {
                    return w.name() + "_DEC";
                }
                return f.getEndRound() == null ? null : w.name() + "_R" + f.getEndRound();
            default:
                return null;
        }
    }

    private static String shortMethod(FightMethod m) {
        return switch (m) {
            case KO_TKO -> "KO";
            case SUBMISSION -> "SUB";
            case DECISION -> "DEC";
            case OTHER -> "OTHER";
        };
    }

    private static Market marketOf(String key) {
        try {
            return Market.valueOf(key);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Transactional(readOnly = true)
    public PerformanceDto performance() {
        Map<Market, long[]> totals = new EnumMap<>(Market.class);
        for (Market m : Market.values()) {
            totals.put(m, new long[2]);
        }
        for (PredictionEvaluation e : evaluations.findAll()) {
            long[] t = totals.get(e.getMarket());
            t[0]++;
            if (e.isHit()) {
                t[1]++;
            }
        }
        List<MarketPerformanceDto> markets = new ArrayList<>();
        totals.forEach((m, t) -> markets.add(new MarketPerformanceDto(m.name(), m.label(), t[0], t[1],
                t[0] == 0 ? null : Math.round(1000.0 * t[1] / t[0]) / 10.0)));
        return new PerformanceDto(evaluations.countEvaluatedFights(), markets);
    }
}
