package com.ufcprevisoes.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "fight")
public class Fight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fighter_a_id")
    private Fighter fighterA;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fighter_b_id")
    private Fighter fighterB;

    @Column(name = "weight_class")
    private String weightClass;
    @Column(name = "scheduled_rounds", nullable = false)
    private int scheduledRounds = 3;
    @Column(name = "bout_order", nullable = false)
    private int boutOrder;
    @Enumerated(EnumType.STRING)
    @Column(name = "card_segment", nullable = false)
    private CardSegment cardSegment = CardSegment.MAIN;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status = EventStatus.SCHEDULED;

    @Enumerated(EnumType.STRING)
    private Winner winner;
    @Enumerated(EnumType.STRING)
    private FightMethod method;
    @Column(name = "end_round")
    private Integer endRound;
    @Column(name = "end_clock_seconds")
    private Integer endClockSeconds;
    @Column(name = "odds_probability_a")
    private Double oddsProbabilityA;

    protected Fight() {
    }

    public Fight(String externalId, Event event) {
        this.externalId = externalId;
        this.event = event;
    }

    /** Segundos desde o início da luta até o fim (null se não terminou). */
    public Integer elapsedSeconds() {
        if (endRound == null || endClockSeconds == null) {
            return null;
        }
        return (endRound - 1) * 300 + endClockSeconds;
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public Event getEvent() { return event; }
    public Fighter getFighterA() { return fighterA; }
    public void setFighterA(Fighter fighterA) { this.fighterA = fighterA; }
    public Fighter getFighterB() { return fighterB; }
    public void setFighterB(Fighter fighterB) { this.fighterB = fighterB; }
    public String getWeightClass() { return weightClass; }
    public void setWeightClass(String weightClass) { this.weightClass = weightClass; }
    public int getScheduledRounds() { return scheduledRounds; }
    public void setScheduledRounds(int scheduledRounds) { this.scheduledRounds = scheduledRounds; }
    public int getBoutOrder() { return boutOrder; }
    public void setBoutOrder(int boutOrder) { this.boutOrder = boutOrder; }
    public CardSegment getCardSegment() { return cardSegment; }
    public void setCardSegment(CardSegment cardSegment) { this.cardSegment = cardSegment; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
    public Winner getWinner() { return winner; }
    public void setWinner(Winner winner) { this.winner = winner; }
    public FightMethod getMethod() { return method; }
    public void setMethod(FightMethod method) { this.method = method; }
    public Integer getEndRound() { return endRound; }
    public void setEndRound(Integer endRound) { this.endRound = endRound; }
    public Integer getEndClockSeconds() { return endClockSeconds; }
    public void setEndClockSeconds(Integer endClockSeconds) { this.endClockSeconds = endClockSeconds; }
    public Double getOddsProbabilityA() { return oddsProbabilityA; }
    public void setOddsProbabilityA(Double oddsProbabilityA) { this.oddsProbabilityA = oddsProbabilityA; }
}
