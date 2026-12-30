package com.ufcprevisoes.services;

import com.ufcprevisoes.dtos.PredictionDto;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.Prediction;
import com.ufcprevisoes.mappers.FighterMapper;
import com.ufcprevisoes.prediction.FighterInput;
import com.ufcprevisoes.prediction.MarketCalculator;
import com.ufcprevisoes.prediction.MarketView;
import com.ufcprevisoes.prediction.ModelOutput;
import com.ufcprevisoes.prediction.PredictionModel;
import com.ufcprevisoes.prediction.ReasonGenerator;
import com.ufcprevisoes.repositories.PredictionRepository;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** Gera, congela e exibe previsões (RF-03, RF-04). */
@Service
public class PredictionService {

    private static final TypeReference<Map<String, List<String>>> REASONS = new TypeReference<>() {
    };

    private final PredictionModel model;
    private final MarketCalculator calculator;
    private final ReasonGenerator reasonGenerator;
    private final FighterMapper fighterMapper;
    private final PredictionRepository predictions;
    private final ObjectMapper mapper;

    public PredictionService(PredictionModel model, MarketCalculator calculator, ReasonGenerator reasonGenerator,
                             FighterMapper fighterMapper, PredictionRepository predictions, ObjectMapper mapper) {
        this.model = model;
        this.calculator = calculator;
        this.reasonGenerator = reasonGenerator;
        this.fighterMapper = fighterMapper;
        this.predictions = predictions;
        this.mapper = mapper;
    }

    /** Gera ou recalcula a previsão da luta. Previsão congelada nunca muda. Retorna true se gravou. */
    public boolean refresh(Fight fight, Instant now) {
        Prediction p = predictions.findByFight(fight).orElseGet(() -> new Prediction(fight));
        if (p.isFrozen()) {
            return false;
        }
        FighterInput a = fighterMapper.toInput(fight.getFighterA());
        FighterInput b = fighterMapper.toInput(fight.getFighterB());
        ModelOutput o = model.predict(a, b, fight.getWeightClass(), fight.getScheduledRounds(), fight.getOddsProbabilityA());
        List<MarketView> markets = calculator.markets(o, fight.getScheduledRounds(), a.name(), b.name());
        p.setAKo(o.aKo());
        p.setASub(o.aSub());
        p.setADec(o.aDec());
        p.setBKo(o.bKo());
        p.setBSub(o.bSub());
        p.setBDec(o.bDec());
        p.setFinishShares(o.finishShares());
        p.setUsedOdds(o.usedOdds());
        p.setModelVersion(PredictionModel.VERSION);
        p.setReasons(mapper.writeValueAsString(reasonGenerator.reasons(a, b, o, markets)));
        p.setGeneratedAt(now);
        predictions.save(p);
        return true;
    }

    /** Congela as previsões ainda abertas destas lutas. Retorna quantas foram congeladas. */
    public int freeze(Collection<Fight> fights, Instant now) {
        int count = 0;
        for (Prediction p : predictions.findByFightIn(fights)) {
            if (!p.isFrozen()) {
                p.setFrozenAt(now);
                predictions.save(p);
                count++;
            }
        }
        return count;
    }

    public ModelOutput output(Prediction p) {
        return new ModelOutput(p.getAKo(), p.getASub(), p.getADec(), p.getBKo(), p.getBSub(), p.getBDec(),
                p.finishShares(), p.isUsedOdds(), Double.NaN, null);
    }

    public List<MarketView> markets(Prediction p, Fight fight) {
        return calculator.markets(output(p), fight.getScheduledRounds(), fight.getFighterA().getName(),
                fight.getFighterB().getName());
    }

    public PredictionDto toDto(Prediction p, Fight fight) {
        return new PredictionDto(p.getModelVersion(), p.isFrozen(), p.getFrozenAt(), p.getGeneratedAt(), p.isUsedOdds(),
                markets(p, fight), reasons(p));
    }

    private Map<String, List<String>> reasons(Prediction p) {
        if (p.getReasons() == null) {
            return Map.of();
        }
        try {
            return mapper.readValue(p.getReasons(), REASONS);
        } catch (JacksonException e) {
            return Map.of();
        }
    }
}
