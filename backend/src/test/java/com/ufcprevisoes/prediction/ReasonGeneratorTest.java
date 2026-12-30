package com.ufcprevisoes.prediction;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReasonGeneratorTest {

    private final PredictionModel model = new PredictionModel();
    private final MarketCalculator calc = new MarketCalculator();
    private final ReasonGenerator generator = new ReasonGenerator();

    @Test
    void geraAvaliacaoParaCadaTipoDeAposta() {
        FighterInput a = Fighters.veteranoNocauteador();
        FighterInput b = Fighters.finalizador();
        ModelOutput o = model.predict(a, b, "Middleweight", 3, 0.6);
        List<MarketView> markets = calc.markets(o, 3, a.name(), b.name());

        Map<String, List<String>> r = generator.reasons(a, b, o, markets);

        assertThat(r).containsOnlyKeys("winner", "method", "rounds", "decision", "round");
        assertThat(r.values()).allSatisfy(list -> assertThat(list).isNotEmpty());
        assertThat(r.get("winner").get(0)).contains("favorito");
        assertThat(r.get("winner")).anyMatch(s -> s.contains("odds"));
        assertThat(r.get("method")).anyMatch(s -> s.contains("Garcia nunca venceu por finalização"));
    }

    @Test
    void avisaQuandoHaPoucasEstatisticas() {
        FighterInput a = Fighters.veteranoNocauteador();
        FighterInput b = Fighters.iniciante();
        ModelOutput o = model.predict(a, b, "Lightweight", 3, null);

        Map<String, List<String>> r = generator.reasons(a, b, o, calc.markets(o, 3, a.name(), b.name()));

        assertThat(r.get("winner")).anyMatch(s -> s.startsWith("Ressalva: Lutador"));
        assertThat(r.get("winner")).anyMatch(s -> s.contains("perdeu as últimas 2"));
    }
}
