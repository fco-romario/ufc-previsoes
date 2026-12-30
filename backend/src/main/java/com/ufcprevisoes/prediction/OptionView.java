package com.ufcprevisoes.prediction;

/**
 * Uma opção de aposta. probability de 0 a 100; fairOdds = 100 / probability (null abaixo de 0,5%).
 * side: A, B ou N (nenhum lutador).
 */
public record OptionView(String code, String label, double probability, Double fairOdds, String side) {
}
