package com.ufcprevisoes.prediction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Deriva todos os mercados a partir de aKo..bDec + distribuição de término (03-dominio, "Cálculo dos mercados").
 * Mesma lógica do protótipo HTML, agora no backend.
 */
@Component
public class MarketCalculator {

    public List<MarketView> markets(ModelOutput o, int rounds, String nameA, String nameB) {
        String a = shortName(nameA, nameB);
        String b = shortName(nameB, nameA);
        double dec = o.decision();
        double fin = 100 - dec;
        double finA = o.aKo() + o.aSub();
        double finB = o.bKo() + o.bSub();
        double[] shares = o.finishShares();

        List<MarketView> markets = new ArrayList<>();
        markets.add(new MarketView("WINNER", "winner", "Vencedor", List.of(
                option("A", nameA, o.probabilityA(), "A"),
                option("B", nameB, o.probabilityB(), "B"))));

        markets.add(new MarketView("METHOD", "method", "Método de vitória", List.of(
                option("A_KO", a + " por nocaute (KO/TKO)", o.aKo(), "A"),
                option("A_SUB", a + " por finalização", o.aSub(), "A"),
                option("A_DEC", a + " por decisão", o.aDec(), "A"),
                option("B_KO", b + " por nocaute (KO/TKO)", o.bKo(), "B"),
                option("B_SUB", b + " por finalização", o.bSub(), "B"),
                option("B_DEC", b + " por decisão", o.bDec(), "B"))));

        markets.add(new MarketView("HOW_ENDS", "method", "Como a luta termina", List.of(
                option("KO", "Termina por nocaute (qualquer lutador)", o.aKo() + o.bKo(), "N"),
                option("SUB", "Termina por finalização (qualquer lutador)", o.aSub() + o.bSub(), "N"),
                option("DEC", "Vai para a decisão", dec, "N"))));

        for (double line : totalLines(rounds)) {
            double under = under(line, fin, shares);
            String l = lineLabel(line);
            markets.add(new MarketView(totalKey(line), "rounds", "Total de rounds " + l, List.of(
                    option("OVER", "Over " + l, 100 - under, "N"),
                    option("UNDER", "Under " + l, under, "N"))));
        }

        markets.add(new MarketView("DECISION", "decision", "Vai para a decisão?", List.of(
                option("YES", "Sim, vai para a decisão", dec, "N"),
                option("NO", "Não, termina antes do tempo", fin, "N"))));

        List<OptionView> roundOptions = new ArrayList<>();
        for (int r = 0; r < shares.length; r++) {
            roundOptions.add(option("A_R" + (r + 1), a + " no " + (r + 1) + "º round", finA * shares[r], "A"));
        }
        for (int r = 0; r < shares.length; r++) {
            roundOptions.add(option("B_R" + (r + 1), b + " no " + (r + 1) + "º round", finB * shares[r], "B"));
        }
        roundOptions.add(option("A_DEC", a + " por decisão", o.aDec(), "A"));
        roundOptions.add(option("B_DEC", b + " por decisão", o.bDec(), "B"));
        markets.add(new MarketView("ROUND", "round", "Round da vitória", roundOptions));
        return markets;
    }

    /** Chance (0–100) de a luta terminar antes de X.5 rounds (término uniforme dentro do round). */
    static double under(double line, double finish, double[] shares) {
        int full = (int) Math.floor(line);
        double u = 0;
        for (int i = 0; i < full && i < shares.length; i++) {
            u += finish * shares[i];
        }
        if (full < shares.length) {
            u += finish * shares[full] * 0.5;
        }
        return u;
    }

    public static List<Double> totalLines(int rounds) {
        return rounds >= 5 ? List.of(1.5, 2.5, 3.5, 4.5) : List.of(1.5, 2.5);
    }

    public static String totalKey(double line) {
        return "TOTAL_" + String.valueOf(line).replace('.', '_');
    }

    static String lineLabel(double line) {
        return String.format(Locale.ROOT, "%.1f", line).replace('.', ',');
    }

    /** Sobrenome; se os dois lutadores têm o mesmo sobrenome, usa o nome completo. */
    static String shortName(String name, String other) {
        String s = surname(name);
        return s.equalsIgnoreCase(surname(other)) ? name : s;
    }

    static String surname(String name) {
        String[] parts = name.trim().split("\\s+");
        return parts[parts.length - 1];
    }

    static OptionView option(String code, String label, double p, String side) {
        double rounded = Math.round(p * 10) / 10.0;
        Double fair = p > 0.5 ? Math.round(100 / p * 100) / 100.0 : null;
        return new OptionView(code, label, rounded, fair, side);
    }
}
