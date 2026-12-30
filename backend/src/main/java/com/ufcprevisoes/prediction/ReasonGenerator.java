package com.ufcprevisoes.prediction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Gera a avaliação em texto de cada tipo de aposta (RF-03, CA-03.4) a partir dos mesmos números da previsão.
 * Regras simples e verificáveis; sem LLM (ADR 0004).
 */
@Component
public class ReasonGenerator {

    public Map<String, List<String>> reasons(FighterInput a, FighterInput b, ModelOutput o, List<MarketView> markets) {
        Map<String, List<String>> r = new LinkedHashMap<>();
        r.put("winner", winner(a, b, o));
        r.put("method", method(a, b, o));
        r.put("rounds", rounds(a, b, o, markets));
        r.put("decision", decision(a, b, o));
        r.put("round", round(markets));
        return r;
    }

    private List<String> winner(FighterInput a, FighterInput b, ModelOutput o) {
        List<String> out = new ArrayList<>();
        boolean aFav = o.probabilityA() >= o.probabilityB();
        FighterInput fav = aFav ? a : b;
        FighterInput dog = aFav ? b : a;
        double pFav = Math.max(o.probabilityA(), o.probabilityB());
        out.add(String.format(Locale.ROOT, "%s é o favorito, com cerca de %d%% de chance.", fav.name(), Math.round(pFav)));

        if (o.usedOdds()) {
            double oddsFav = aFav ? o.oddsProbabilityA() : 1 - o.oddsProbabilityA();
            double statsFav = aFav ? o.statsProbabilityA() : 1 - o.statsProbabilityA();
            out.add(String.format(Locale.ROOT,
                    "As odds das casas dão %d%% para %s e as estatísticas, %d%%. A previsão combina as duas (65%% odds, 35%% estatísticas).",
                    Math.round(oddsFav * 100), fav.surname(), Math.round(statsFav * 100)));
        }
        String form = formText(fav) ;
        if (form != null) {
            out.add(form);
        }
        String dogForm = formText(dog);
        if (dogForm != null) {
            out.add(dogForm);
        }
        if (a.age() != null && b.age() != null && Math.abs(a.age() - b.age()) >= 4) {
            FighterInput younger = a.age() < b.age() ? a : b;
            out.add(String.format(Locale.ROOT, "%s é %d anos mais novo.", younger.surname(), Math.abs(a.age() - b.age())));
        }
        if (a.reachCm() != null && b.reachCm() != null && Math.abs(a.reachCm() - b.reachCm()) >= 5) {
            FighterInput longer = a.reachCm() > b.reachCm() ? a : b;
            out.add(String.format(Locale.ROOT, "%s tem %d cm a mais de envergadura.", longer.surname(),
                    Math.abs(a.reachCm() - b.reachCm())));
        }
        if (a.sigStrikeAccuracy() != null && b.sigStrikeAccuracy() != null
                && Math.abs(a.sigStrikeAccuracy() - b.sigStrikeAccuracy()) >= 5) {
            FighterInput precise = a.sigStrikeAccuracy() > b.sigStrikeAccuracy() ? a : b;
            FighterInput other = precise == a ? b : a;
            out.add(String.format(Locale.ROOT, "%s acerta mais os golpes significativos (%d%% contra %d%%).",
                    precise.surname(), Math.round(precise.sigStrikeAccuracy()), Math.round(other.sigStrikeAccuracy())));
        }
        for (FighterInput f : List.of(a, b)) {
            if (f.koLosses() >= 3) {
                out.add(String.format(Locale.ROOT, "%s já foi nocauteado %d vezes na carreira.", f.surname(), f.koLosses()));
            }
            if (f.fightsWithStats() < 3) {
                out.add(String.format(Locale.ROOT,
                        "Ressalva: %s tem poucas lutas com estatística na ESPN, então os números dele têm pouca base.", f.surname()));
            }
        }
        return out;
    }

    private String formText(FighterInput f) {
        List<String> rec = f.recentResults();
        if (rec == null || rec.isEmpty()) {
            return null;
        }
        long w = rec.stream().limit(3).filter("W"::equals).count();
        long l = rec.stream().limit(3).filter("L"::equals).count();
        int n = (int) Math.min(3, rec.size());
        if (w == n) {
            return String.format(Locale.ROOT, "%s venceu as últimas %d lutas.", f.surname(), n);
        }
        if (l == n) {
            return String.format(Locale.ROOT, "%s perdeu as últimas %d lutas.", f.surname(), n);
        }
        return String.format(Locale.ROOT, "%s venceu %d das últimas %d lutas.", f.surname(), w, n);
    }

    private List<String> method(FighterInput a, FighterInput b, ModelOutput o) {
        List<String> out = new ArrayList<>();
        String[] labels = {"nocaute", "finalização", "decisão"};
        double[] all = {o.aKo(), o.aSub(), o.aDec(), o.bKo(), o.bSub(), o.bDec()};
        int best = 0;
        for (int i = 1; i < all.length; i++) {
            if (all[i] > all[best]) {
                best = i;
            }
        }
        FighterInput who = best < 3 ? a : b;
        out.add(String.format(Locale.ROOT, "O cenário mais provável é %s por %s (%d%%).", who.surname(), labels[best % 3],
                Math.round(all[best])));
        for (FighterInput f : List.of(a, b)) {
            if (f.wins() > 0) {
                out.add(String.format(Locale.ROOT, "%s: %d vitórias por nocaute, %d por finalização e %d por decisão.",
                        f.surname(), f.koWins(), f.subWins(), f.decisionWins()));
            }
        }
        if (a.subWins() == 0 && b.subWins() > 0) {
            out.add(String.format(Locale.ROOT, "%s nunca venceu por finalização: essa ameaça só existe do lado de %s.",
                    a.surname(), b.surname()));
        } else if (b.subWins() == 0 && a.subWins() > 0) {
            out.add(String.format(Locale.ROOT, "%s nunca venceu por finalização: essa ameaça só existe do lado de %s.",
                    b.surname(), a.surname()));
        }
        return out;
    }

    private List<String> rounds(FighterInput a, FighterInput b, ModelOutput o, List<MarketView> markets) {
        List<String> out = new ArrayList<>();
        MarketView strongest = null;
        for (MarketView m : markets) {
            if ("rounds".equals(m.group()) && (strongest == null || m.top().probability() > strongest.top().probability())) {
                strongest = m;
            }
        }
        if (strongest != null) {
            OptionView t = strongest.top();
            out.add(String.format(Locale.ROOT, "A linha mais forte é %s (%d%%).", t.label(), Math.round(t.probability())));
        }
        double finish = 100 - o.decision();
        out.add(String.format(Locale.ROOT, "Chance de a luta terminar antes do tempo: %d%%.", Math.round(finish)));
        out.add(String.format(Locale.ROOT, "Taxa de finalizações na carreira: %s %d%%, %s %d%%.",
                a.surname(), finishRate(a), b.surname(), finishRate(b)));
        return out;
    }

    private List<String> decision(FighterInput a, FighterInput b, ModelOutput o) {
        List<String> out = new ArrayList<>();
        double dec = o.decision();
        if (dec >= 50) {
            out.add(String.format(Locale.ROOT, "\"Sim\" é a opção favorita (%d%%): a luta tende a ir até o fim.", Math.round(dec)));
        } else {
            out.add(String.format(Locale.ROOT, "\"Não\" é a opção favorita (%d%%): a luta tende a terminar antes do tempo.",
                    Math.round(100 - dec)));
        }
        out.add(String.format(Locale.ROOT, "%s venceu %d%% das lutas por decisão; %s, %d%%.", a.surname(),
                pct(a.decisionWins(), a.wins()), b.surname(), pct(b.decisionWins(), b.wins())));
        return out;
    }

    private List<String> round(List<MarketView> markets) {
        List<String> out = new ArrayList<>();
        for (MarketView m : markets) {
            if ("ROUND".equals(m.key())) {
                OptionView t = m.top();
                out.add(String.format(Locale.ROOT, "A opção mais provável é %s (%d%%).", t.label(), Math.round(t.probability())));
                if (t.code().endsWith("_DEC")) {
                    out.add("A opção por decisão domina; apostar num round específico tem pouco valor aqui.");
                } else {
                    out.add("É uma aposta de odd alta e acerto difícil: é preciso acertar o lutador e o round exato.");
                }
            }
        }
        return out;
    }

    private static int finishRate(FighterInput f) {
        return pct(f.koWins() + f.subWins(), f.wins());
    }

    private static int pct(int part, int total) {
        return total == 0 ? 0 : (int) Math.round(100.0 * part / total);
    }
}
