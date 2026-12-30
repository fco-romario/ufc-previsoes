package com.ufcprevisoes.prediction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class MarketCalculatorTest {

    private final MarketCalculator calc = new MarketCalculator();

    /** Hughes x Kowalkiewicz no protótipo: Over 1,5 = 91%, Over 2,5 = 85%, decisão = 82%. */
    private static final ModelOutput PROTOTIPO = new ModelOutput(4, 6, 35, 5, 3, 47,
            new double[] {0.30, 0.35, 0.35}, false, 0.45, null);

    @Test
    void reproduzOsNumerosDoPrototipo() {
        List<MarketView> m = calc.markets(PROTOTIPO, 3, "Sam Hughes", "Karolina Kowalkiewicz");

        assertThat(option(m, "TOTAL_1_5", "OVER").probability()).isCloseTo(91, within(0.6));
        assertThat(option(m, "TOTAL_2_5", "OVER").probability()).isCloseTo(85, within(0.6));
        assertThat(option(m, "DECISION", "YES").probability()).isEqualTo(82);
        assertThat(option(m, "WINNER", "B").probability()).isEqualTo(55);
        assertThat(m.stream().filter(x -> x.key().equals("METHOD")).findFirst().orElseThrow().top().code()).isEqualTo("B_DEC");
    }

    @Test
    void cadaMercadoSoma100() {
        List<MarketView> m = calc.markets(PROTOTIPO, 3, "Sam Hughes", "Karolina Kowalkiewicz");

        for (MarketView market : m) {
            double sum = market.options().stream().mapToDouble(OptionView::probability).sum();
            assertThat(sum).as(market.key()).isCloseTo(100, within(0.5));
        }
    }

    @Test
    void lutaDe5RoundsTemQuatroLinhasDeTotal() {
        ModelOutput o = new ModelOutput(12, 9, 22, 30, 0, 27, new double[] {0.3, 0.25, 0.2, 0.15, 0.1}, false, 0.43, null);
        List<MarketView> m = calc.markets(o, 5, "Yair Rodriguez", "Steve Garcia");

        assertThat(m).extracting(MarketView::key).contains("TOTAL_1_5", "TOTAL_2_5", "TOTAL_3_5", "TOTAL_4_5");
        assertThat(option(m, "TOTAL_1_5", "OVER").probability()).isCloseTo(78, within(0.6));
        assertThat(option(m, "TOTAL_4_5", "OVER").probability()).isCloseTo(52, within(0.6));
        assertThat(option(m, "METHOD", "B_KO").label()).isEqualTo("Garcia por nocaute (KO/TKO)");
    }

    @Test
    void sobrenomesIguaisUsamNomeCompleto() {
        List<MarketView> m = calc.markets(PROTOTIPO, 3, "Yair Rodriguez", "Daniel Rodriguez");

        assertThat(option(m, "METHOD", "A_KO").label()).startsWith("Yair Rodriguez");
    }

    @Test
    void oddJustaEInversoDaChance() {
        assertThat(MarketCalculator.option("X", "x", 50, "N").fairOdds()).isEqualTo(2.0);
        assertThat(MarketCalculator.option("X", "x", 0.1, "N").fairOdds()).isNull();
    }

    private static OptionView option(List<MarketView> markets, String key, String code) {
        return markets.stream().filter(m -> m.key().equals(key)).findFirst().orElseThrow()
                .options().stream().filter(o -> o.code().equals(code)).findFirst().orElseThrow();
    }
}
