package com.ufcprevisoes.dtos;

public record EvaluationDto(String market, String predictedCode, String predictedOption, double probability, boolean hit) {
}
