package com.ufcprevisoes.entities;

/** Tipos de aposta avaliados contra o resultado. */
public enum Market {
    WINNER("Vencedor"),
    METHOD("Método de vitória"),
    TOTAL_1_5("Total de rounds 1,5"),
    TOTAL_2_5("Total de rounds 2,5"),
    TOTAL_3_5("Total de rounds 3,5"),
    TOTAL_4_5("Total de rounds 4,5"),
    DECISION("Vai para a decisão?"),
    ROUND("Round da vitória");

    private final String label;

    Market(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Linha de total de rounds (1.5, 2.5...) ou null se o mercado não é de total. */
    public Double totalLine() {
        return switch (this) {
            case TOTAL_1_5 -> 1.5;
            case TOTAL_2_5 -> 2.5;
            case TOTAL_3_5 -> 3.5;
            case TOTAL_4_5 -> 4.5;
            default -> null;
        };
    }

    public static Market totalFor(double line) {
        for (Market m : values()) {
            if (m.totalLine() != null && m.totalLine() == line) {
                return m;
            }
        }
        throw new IllegalArgumentException("Linha sem mercado: " + line);
    }
}
