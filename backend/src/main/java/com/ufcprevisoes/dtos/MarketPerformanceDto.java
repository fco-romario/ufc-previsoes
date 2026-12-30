package com.ufcprevisoes.dtos;

/** hitRate de 0 a 100, ou null se nada foi avaliado nesse mercado. */
public record MarketPerformanceDto(String market, String label, long evaluated, long hits, Double hitRate) {
}
