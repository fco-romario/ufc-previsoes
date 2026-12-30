package com.ufcprevisoes.prediction;

import java.util.List;

/** Lutadores de exemplo para os testes do modelo. */
final class Fighters {

    private Fighters() {
    }

    static FighterInput veteranoNocauteador() {
        return new FighterInput("Steve Garcia", 34, 191, 19, 6, 0, 15, 2, 0, 1, 10, 45.0, 49.0, 0.5, 0.2,
                List.of("W", "W", "W"));
    }

    static FighterInput finalizador() {
        return new FighterInput("Robert Valentin", 31, 196, 13, 6, 0, 3, 3, 9, 1, 6, 15.0, 55.0, 1.0, 2.5,
                List.of("W", "W", "L"));
    }

    static FighterInput iniciante() {
        return new FighterInput("Novo Lutador", 25, 180, 5, 3, 0, 4, 2, 1, 1, 1, null, null, null, null, List.of("L", "L"));
    }
}
