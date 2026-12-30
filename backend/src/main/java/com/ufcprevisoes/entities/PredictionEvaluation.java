package com.ufcprevisoes.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "prediction_evaluation")
public class PredictionEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "fight_id")
    private Fight fight;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Market market;

    @Column(name = "predicted_code", nullable = false)
    private String predictedCode;

    @Column(name = "predicted_option", nullable = false)
    private String predictedOption;

    private double probability;
    private boolean hit;

    protected PredictionEvaluation() {
    }

    public PredictionEvaluation(Fight fight, Market market, String predictedCode, String predictedOption,
                                double probability, boolean hit) {
        this.fight = fight;
        this.market = market;
        this.predictedCode = predictedCode;
        this.predictedOption = predictedOption;
        this.probability = probability;
        this.hit = hit;
    }

    public Long getId() { return id; }
    public Fight getFight() { return fight; }
    public Market getMarket() { return market; }
    public String getPredictedCode() { return predictedCode; }
    public String getPredictedOption() { return predictedOption; }
    public double getProbability() { return probability; }
    public boolean isHit() { return hit; }
}
