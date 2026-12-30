package com.ufcprevisoes.dtos;

import java.util.List;

public record PerformanceDto(long evaluatedFights, List<MarketPerformanceDto> markets) {
}
