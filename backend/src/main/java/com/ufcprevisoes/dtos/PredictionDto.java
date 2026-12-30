package com.ufcprevisoes.dtos;

import com.ufcprevisoes.prediction.MarketView;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record PredictionDto(
        String modelVersion,
        boolean frozen,
        Instant frozenAt,
        Instant generatedAt,
        boolean usedOdds,
        List<MarketView> markets,
        Map<String, List<String>> reasons) {
}
