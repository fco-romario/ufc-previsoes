package com.ufcprevisoes.dtos;

import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;

/** endClock no formato mm:ss. */
public record ResultDto(Winner winner, FightMethod method, Integer endRound, String endClock) {
}
