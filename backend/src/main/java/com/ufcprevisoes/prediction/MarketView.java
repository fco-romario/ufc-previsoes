package com.ufcprevisoes.prediction;

import java.util.Comparator;
import java.util.List;

/** Um tipo de aposta com suas opções. group: winner, method, rounds, decision, round. */
public record MarketView(String key, String group, String label, List<OptionView> options) {

    /** Opção mais provável (empate: a primeira da lista). */
    public OptionView top() {
        return options.stream().max(Comparator.comparingDouble(OptionView::probability)).orElseThrow();
    }
}
