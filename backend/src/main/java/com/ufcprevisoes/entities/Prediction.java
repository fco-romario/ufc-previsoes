package com.ufcprevisoes.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Arrays;
import java.util.stream.Collectors;

@Entity
@Table(name = "prediction")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "fight_id", unique = true)
    private Fight fight;

    @Column(name = "a_ko") private double aKo;
    @Column(name = "a_sub") private double aSub;
    @Column(name = "a_dec") private double aDec;
    @Column(name = "b_ko") private double bKo;
    @Column(name = "b_sub") private double bSub;
    @Column(name = "b_dec") private double bDec;

    /** Frações de término por round, separadas por ";" (ex.: "0.48;0.30;0.22"). */
    @Column(name = "finish_round_shares", nullable = false)
    private String finishRoundShares;

    @Column(name = "model_version", nullable = false)
    private String modelVersion;
    @Column(name = "used_odds", nullable = false)
    private boolean usedOdds;
    /** JSON: grupo -> lista de frases. */
    private String reasons;
    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;
    @Column(name = "frozen_at")
    private Instant frozenAt;

    protected Prediction() {
    }

    public Prediction(Fight fight) {
        this.fight = fight;
    }

    public boolean isFrozen() {
        return frozenAt != null;
    }

    public double[] finishShares() {
        return Arrays.stream(finishRoundShares.split(";")).mapToDouble(Double::parseDouble).toArray();
    }

    public void setFinishShares(double[] shares) {
        this.finishRoundShares = Arrays.stream(shares).mapToObj(d -> String.format(java.util.Locale.ROOT, "%.4f", d))
                .collect(Collectors.joining(";"));
    }

    public Long getId() { return id; }
    public Fight getFight() { return fight; }
    public double getAKo() { return aKo; }
    public void setAKo(double v) { this.aKo = v; }
    public double getASub() { return aSub; }
    public void setASub(double v) { this.aSub = v; }
    public double getADec() { return aDec; }
    public void setADec(double v) { this.aDec = v; }
    public double getBKo() { return bKo; }
    public void setBKo(double v) { this.bKo = v; }
    public double getBSub() { return bSub; }
    public void setBSub(double v) { this.bSub = v; }
    public double getBDec() { return bDec; }
    public void setBDec(double v) { this.bDec = v; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public boolean isUsedOdds() { return usedOdds; }
    public void setUsedOdds(boolean usedOdds) { this.usedOdds = usedOdds; }
    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public Instant getFrozenAt() { return frozenAt; }
    public void setFrozenAt(Instant frozenAt) { this.frozenAt = frozenAt; }
}
