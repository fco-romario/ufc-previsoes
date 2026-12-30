package com.ufcprevisoes.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Prediction;
import com.ufcprevisoes.entities.Winner;
import com.ufcprevisoes.repositories.EventRepository;
import com.ufcprevisoes.repositories.FightRepository;
import com.ufcprevisoes.repositories.PredictionEvaluationRepository;
import com.ufcprevisoes.repositories.PredictionRepository;
import com.ufcprevisoes.sources.SourceUnavailableException;
import com.ufcprevisoes.support.FakeFightDataSource;
import com.ufcprevisoes.support.MutableClock;
import com.ufcprevisoes.support.TestSourceConfig;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

/** Fluxo completo com fonte falsa: sincroniza, prevê, congela, registra resultado e avalia. */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestSourceConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class SyncServiceIT {

    @Autowired SyncService sync;
    @Autowired FakeFightDataSource source;
    @Autowired MutableClock clock;
    @Autowired EventRepository events;
    @Autowired FightRepository fights;
    @Autowired PredictionRepository predictions;
    @Autowired PredictionEvaluationRepository evaluations;
    @Autowired EvaluationService evaluationService;

    @BeforeEach
    void antesDoEvento() {
        clock.set(Instant.parse("2027-01-10T12:00:00Z"));
    }

    @Test
    void sincronizaEventoCardLutadoresEPrevisoes() {
        var summary = sync.syncAll();

        assertThat(summary.events()).isEqualTo(1);
        assertThat(summary.fights()).isEqualTo(2);
        assertThat(summary.fighters()).isEqualTo(4);
        assertThat(summary.predictions()).isEqualTo(2);
        Event e = events.findByExternalId("e1").orElseThrow();
        assertThat(e.getStatus()).isEqualTo(EventStatus.SCHEDULED);
        Fight main = fights.findByExternalId("f1").orElseThrow();
        assertThat(main.getScheduledRounds()).isEqualTo(5);
        assertThat(main.getOddsProbabilityA()).isEqualTo(0.45);
        Prediction p = predictions.findByFight(main).orElseThrow();
        assertThat(p.isFrozen()).isFalse();
        assertThat(p.isUsedOdds()).isTrue();
        assertThat(p.getAKo() + p.getASub() + p.getADec() + p.getBKo() + p.getBSub() + p.getBDec()).isCloseTo(100.0,
                org.assertj.core.api.Assertions.within(1e-6));
    }

    @Test
    void sincronizarDeNovoNaoDuplica() {
        sync.syncAll();
        int chamadas = source.fighterCalls;
        sync.syncAll();

        assertThat(events.count()).isEqualTo(1);
        assertThat(fights.count()).isEqualTo(2);
        assertThat(source.fighterCalls).as("lutadores recém-sincronizados não são buscados de novo").isEqualTo(chamadas);
    }

    @Test
    void lutaQueSaiDoCardFicaCancelada() {
        sync.syncAll();
        source.fights = new ArrayList<>(List.of(FakeFightDataSource.defaultFights().get(0)));
        sync.syncAll();

        assertThat(fights.findByExternalId("f2").orElseThrow().getStatus()).isEqualTo(EventStatus.CANCELED);
    }

    @Test
    void congelaQuandoOEventoComecaENaoMudaMais() {
        sync.syncAll();
        Fight main = fights.findByExternalId("f1").orElseThrow();
        double antes = predictions.findByFight(main).orElseThrow().getAKo();

        clock.set(FakeFightDataSource.START.plusSeconds(60));
        var summary = sync.syncResults();
        assertThat(summary.frozen()).isEqualTo(2);
        Prediction congelada = predictions.findByFight(main).orElseThrow();
        assertThat(congelada.getFrozenAt()).isEqualTo(FakeFightDataSource.START.plusSeconds(60));

        sync.syncAll();
        assertThat(predictions.findByFight(main).orElseThrow().getAKo()).isEqualTo(antes);
        assertThat(predictions.findByFight(main).orElseThrow().getFrozenAt()).isEqualTo(congelada.getFrozenAt());
    }

    @Test
    void registraResultadoEAvaliaAcertos() {
        sync.syncAll();
        clock.set(FakeFightDataSource.START.plusSeconds(60));
        sync.syncResults();

        clock.set(FakeFightDataSource.START.plusSeconds(4 * 3600));
        source.eventStatus = EventStatus.COMPLETED;
        source.fights = new ArrayList<>(List.of(
                FakeFightDataSource.fight("f1", "a1", "Yair Rodriguez", "b1", "Steve Garcia", 5, 1, EventStatus.COMPLETED,
                        Winner.B, FightMethod.KO_TKO, 2, 162),
                FakeFightDataSource.fight("f2", "a2", "Daniel Rodriguez", "b2", "Roberto Soldic", 3, 2, EventStatus.COMPLETED,
                        Winner.B, FightMethod.DECISION, 3, 300)));
        var summary = sync.syncResults();

        assertThat(summary.results()).isEqualTo(2);
        Fight main = fights.findByExternalId("f1").orElseThrow();
        assertThat(main.getWinner()).isEqualTo(Winner.B);
        assertThat(main.getEndRound()).isEqualTo(2);
        assertThat(events.findByExternalId("e1").orElseThrow().getStatus()).isEqualTo(EventStatus.COMPLETED);
        // luta de 5 rounds: vencedor, método, 4 linhas de total, decisão e round = 8 mercados
        assertThat(evaluations.findByFightIn(List.of(main))).hasSize(8);
        var perf = evaluationService.performance();
        assertThat(perf.evaluatedFights()).isEqualTo(2);
        assertThat(perf.markets()).anySatisfy(m -> {
            assertThat(m.market()).isEqualTo("WINNER");
            assertThat(m.evaluated()).isEqualTo(2);
        });
    }

    @Test
    void lutaSemPrevisaoCongeladaNaoEAvaliada() {
        clock.set(FakeFightDataSource.START.plusSeconds(4 * 3600));
        source.eventStatus = EventStatus.COMPLETED;
        source.fights = new ArrayList<>(List.of(FakeFightDataSource.fight("f1", "a1", "Yair Rodriguez", "b1",
                "Steve Garcia", 5, 1, EventStatus.COMPLETED, Winner.A, FightMethod.DECISION, 5, 300)));
        sync.syncAll();

        assertThat(predictions.count()).isZero();
        assertThat(evaluations.count()).isZero();
    }

    @Test
    void fonteForaDoArNaoApagaDados() {
        sync.syncAll();
        source.failing = true;

        assertThatThrownBy(() -> sync.syncAll()).isInstanceOf(SourceUnavailableException.class);
        assertThat(events.count()).isEqualTo(1);
        assertThat(predictions.count()).isEqualTo(2);
    }
}
