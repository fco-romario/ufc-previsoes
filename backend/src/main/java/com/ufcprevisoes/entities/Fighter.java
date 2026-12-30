package com.ufcprevisoes.entities;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "fighter")
public class Fighter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(nullable = false)
    private String name;

    private String nickname;
    private String country;
    @Column(name = "photo_url")
    private String photoUrl;
    private String stance;
    @Column(name = "weight_class")
    private String weightClass;
    private Integer age;
    @Column(name = "height_cm")
    private Integer heightCm;
    @Column(name = "reach_cm")
    private Integer reachCm;

    private int wins;
    private int losses;
    private int draws;
    @Column(name = "ko_wins")
    private int koWins;
    @Column(name = "ko_losses")
    private int koLosses;
    @Column(name = "sub_wins")
    private int subWins;
    @Column(name = "sub_losses")
    private int subLosses;

    @Column(name = "fights_with_stats")
    private int fightsWithStats;
    @Column(name = "sig_strikes_landed_per_fight")
    private Double sigStrikesLandedPerFight;
    @Column(name = "sig_strike_accuracy")
    private Double sigStrikeAccuracy;
    @Column(name = "knockdowns_per_fight")
    private Double knockdownsPerFight;
    @Column(name = "takedowns_per_fight")
    private Double takedownsPerFight;
    @Column(name = "takedown_accuracy")
    private Double takedownAccuracy;
    @Column(name = "sub_attempts_per_fight")
    private Double subAttemptsPerFight;

    /** JSON com as últimas lutas (ver RecentResult). */
    @Column(name = "recent_results")
    private String recentResults;

    @Column(name = "synced_at")
    private Instant syncedAt;

    protected Fighter() {
    }

    public Fighter(String externalId) {
        this.externalId = externalId;
    }

    public int getDecisionWins() { return Math.max(0, wins - koWins - subWins); }
    public int getDecisionLosses() { return Math.max(0, losses - koLosses - subLosses); }
    public int getTotalFights() { return wins + losses + draws; }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getStance() { return stance; }
    public void setStance(String stance) { this.stance = stance; }
    public String getWeightClass() { return weightClass; }
    public void setWeightClass(String weightClass) { this.weightClass = weightClass; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Integer getHeightCm() { return heightCm; }
    public void setHeightCm(Integer heightCm) { this.heightCm = heightCm; }
    public Integer getReachCm() { return reachCm; }
    public void setReachCm(Integer reachCm) { this.reachCm = reachCm; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }
    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }
    public int getKoWins() { return koWins; }
    public void setKoWins(int koWins) { this.koWins = koWins; }
    public int getKoLosses() { return koLosses; }
    public void setKoLosses(int koLosses) { this.koLosses = koLosses; }
    public int getSubWins() { return subWins; }
    public void setSubWins(int subWins) { this.subWins = subWins; }
    public int getSubLosses() { return subLosses; }
    public void setSubLosses(int subLosses) { this.subLosses = subLosses; }
    public int getFightsWithStats() { return fightsWithStats; }
    public void setFightsWithStats(int fightsWithStats) { this.fightsWithStats = fightsWithStats; }
    public Double getSigStrikesLandedPerFight() { return sigStrikesLandedPerFight; }
    public void setSigStrikesLandedPerFight(Double v) { this.sigStrikesLandedPerFight = v; }
    public Double getSigStrikeAccuracy() { return sigStrikeAccuracy; }
    public void setSigStrikeAccuracy(Double v) { this.sigStrikeAccuracy = v; }
    public Double getKnockdownsPerFight() { return knockdownsPerFight; }
    public void setKnockdownsPerFight(Double v) { this.knockdownsPerFight = v; }
    public Double getTakedownsPerFight() { return takedownsPerFight; }
    public void setTakedownsPerFight(Double v) { this.takedownsPerFight = v; }
    public Double getTakedownAccuracy() { return takedownAccuracy; }
    public void setTakedownAccuracy(Double v) { this.takedownAccuracy = v; }
    public Double getSubAttemptsPerFight() { return subAttemptsPerFight; }
    public void setSubAttemptsPerFight(Double v) { this.subAttemptsPerFight = v; }
    public String getRecentResults() { return recentResults; }
    public void setRecentResults(String recentResults) { this.recentResults = recentResults; }
    public Instant getSyncedAt() { return syncedAt; }
    public void setSyncedAt(Instant syncedAt) { this.syncedAt = syncedAt; }
}
