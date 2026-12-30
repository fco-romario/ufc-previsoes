package com.ufcprevisoes.sources;

import static org.assertj.core.api.Assertions.assertThat;

import com.ufcprevisoes.entities.CardSegment;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.node.MissingNode;

class EspnParserTest {

    @Test
    void calendarListaProximosEventosComIdData() {
        List<SourceEventRef> refs = EspnParser.calendar(EspnFixtures.load("scoreboard-calendar.json"));

        assertThat(refs).isNotEmpty();
        assertThat(refs.get(0).externalId()).isEqualTo("600062421");
        assertThat(refs.get(0).name()).isEqualTo("UFC Fight Night: Rodriguez vs. Garcia");
        assertThat(refs.get(0).startsAt()).isEqualTo(Instant.parse("2027-01-17T01:00:00Z"));
    }

    @Test
    void eventoFuturoTemCardCompletoComLutadorAOrdemUm() {
        SourceEvent e = EspnParser.event(EspnFixtures.load("scoreboard-upcoming.json"), "600062421").orElseThrow();

        assertThat(e.name()).isEqualTo("UFC Fight Night: Rodriguez vs. Garcia");
        assertThat(e.status()).isEqualTo(EventStatus.SCHEDULED);
        assertThat(e.startsAt()).isEqualTo(Instant.parse("2027-01-16T22:00:00Z"));
        assertThat(e.venue()).startsWith("American Airlines Center, Dallas");
        assertThat(e.fights()).hasSize(14);
        SourceFight first = e.fights().get(0);
        // McVey é ordem 2 na ESPN, então é o lutador B; da Lapa (ordem 1) é A
        assertThat(first.fighterAName()).isEqualTo("Douglas da Lapa");
        assertThat(first.fighterBName()).isEqualTo("Jackson McVey");
        assertThat(first.scheduledRounds()).isEqualTo(3);
        assertThat(first.winner()).isNull();
        assertThat(e.fights()).anyMatch(f -> f.fighterAName().contains("Rodriguez") || f.fighterBName().contains("Yair"));
    }

    @Test
    void eventoInexistenteRetornaVazio() {
        assertThat(EspnParser.event(EspnFixtures.load("scoreboard-upcoming.json"), "1")).isEmpty();
    }

    @Test
    void eventoEncerradoTemVencedorRoundETempo() {
        SourceEvent e = EspnParser.event(EspnFixtures.load("scoreboard-completed.json"), "600061182").orElseThrow();

        assertThat(e.status()).isEqualTo(EventStatus.COMPLETED);
        SourceFight walker = e.fights().stream().filter(f -> f.externalId().equals("401912274")).findFirst().orElseThrow();
        assertThat(walker.status()).isEqualTo(EventStatus.COMPLETED);
        assertThat(walker.fighterAName()).isEqualTo("Johnny Walker");
        assertThat(walker.winner()).isEqualTo(Winner.A);
        assertThat(walker.endRound()).isEqualTo(1);
        assertThat(walker.endClockSeconds()).isEqualTo(215);
    }

    @Test
    void detalhesDaCompeticaoDefinemOrdemESegmento() {
        SourceEvent e = EspnParser.event(EspnFixtures.load("scoreboard-upcoming.json"), "600062421").orElseThrow();
        SourceFight f = e.fights().get(0);

        SourceFight detailed = EspnParser.applyCompetitionDetails(f, EspnFixtures.load("competition-upcoming.json"));

        assertThat(detailed.boutOrder()).isEqualTo(14);
        assertThat(detailed.cardSegment()).isEqualTo(CardSegment.PRELIMS);
    }

    @Test
    void statusDefineMetodo() {
        SourceFight base = fight(Winner.A);

        assertThat(EspnParser.applyResult(base, EspnFixtures.load("status-ko.json")).method()).isEqualTo(FightMethod.KO_TKO);
        assertThat(EspnParser.applyResult(base, EspnFixtures.load("status-submission.json")).method())
                .isEqualTo(FightMethod.SUBMISSION);
        assertThat(EspnParser.applyResult(base, EspnFixtures.load("status-decision.json")).method())
                .isEqualTo(FightMethod.DECISION);
    }

    @Test
    void oddsViramProbabilidadeSemMargem() {
        double p = EspnParser.oddsProbabilityA(EspnFixtures.load("odds-available.json")).orElseThrow();

        // -192 x +160: favorita (ordem 1) com ~63%
        assertThat(p).isBetween(0.62, 0.64);
        assertThat(EspnParser.oddsProbabilityA(EspnFixtures.load("odds-empty.json"))).isEmpty();
    }

    @Test
    void lutadorTemPerfilCartelEMedias() {
        SourceFighter f = EspnParser.fighter(EspnFixtures.load("athlete-profile.json"),
                EspnFixtures.load("athlete-stats.json"), List.of());

        assertThat(f.name()).isEqualTo("Yair Rodriguez");
        assertThat(f.nickname()).isEqualTo("El Pantera");
        assertThat(f.country()).isEqualTo("Mexico");
        assertThat(f.wins()).isEqualTo(21);
        assertThat(f.losses()).isEqualTo(5);
        assertThat(f.koWins()).isEqualTo(9);
        assertThat(f.koLosses()).isEqualTo(3);
        assertThat(f.subWins()).isEqualTo(5);
        assertThat(f.subLosses()).isEqualTo(1);
        assertThat(f.heightCm()).isEqualTo(180);
        assertThat(f.reachCm()).isEqualTo(180);
        assertThat(f.age()).isEqualTo(34);
        assertThat(f.stance()).isEqualTo("Orthodox");
        assertThat(f.photoUrl()).contains("3155420");
        assertThat(f.fightsWithStats()).isGreaterThan(10);
        assertThat(f.sigStrikeAccuracy()).isBetween(20.0, 80.0);
        assertThat(f.sigStrikesLandedPerFight()).isPositive();
    }

    @Test
    void lutadorSemEstatisticasFicaComMediasNulas() {
        SourceFighter f = EspnParser.fighter(EspnFixtures.load("athlete-profile.json"), MissingNode.getInstance(), List.of());

        assertThat(f.fightsWithStats()).isZero();
        assertThat(f.sigStrikeAccuracy()).isNull();
    }

    @Test
    void historicoDaLutaRecenteDoPontoDeVistaDoLutador() {
        var refs = EspnParser.recentFightRefs(EspnFixtures.load("athlete-overview.json"), 3);
        assertThat(refs).hasSize(3);
        assertThat(refs.get(0)).containsExactly("600053165", "401760309");

        RecentResult r = EspnParser.recentResult(EspnFixtures.load("competition-history.json"),
                EspnFixtures.load("status-decision.json"), "3155420", "Patricio Pitbull");
        assertThat(r.result()).isEqualTo("W");
        assertThat(r.opponent()).isEqualTo("Patricio Pitbull");
        assertThat(r.date()).isEqualTo("2025-04-13");
        assertThat(EspnParser.opponentId(EspnFixtures.load("competition-history.json"), "3155420")).contains("2532870");
    }

    @Test
    void linhasZeradasNaoDiluemAsMedias() {
        // Bug: lutas sem estatística (linhas zeradas da ESPN) entravam na média e derrubavam os números.
        String json = """
                {"categories":[
                  {"displayName":"striking","labels":["SSL","SSA","KD"],"statistics":[
                    {"eventId":"1","stats":["40","80","1"]},
                    {"eventId":"2","stats":["0","0","0"]}]},
                  {"displayName":"Clinch","labels":["TDL","TDA"],"statistics":[
                    {"eventId":"1","stats":["2","4"]},
                    {"eventId":"2","stats":["0","0"]}]},
                  {"displayName":"Ground","labels":["SM"],"statistics":[
                    {"eventId":"1","stats":["1"]},
                    {"eventId":"2","stats":["0"]}]}]}
                """;
        var stats = tools.jackson.databind.json.JsonMapper.builder().build().readTree(json);

        SourceFighter f = EspnParser.fighter(EspnFixtures.load("athlete-profile.json"), stats, List.of());

        assertThat(f.fightsWithStats()).isEqualTo(1);
        assertThat(f.sigStrikesLandedPerFight()).isEqualTo(40.0);
        assertThat(f.sigStrikeAccuracy()).isEqualTo(50.0);
        assertThat(f.takedownsPerFight()).isEqualTo(2.0);
        assertThat(f.subAttemptsPerFight()).isEqualTo(1.0);
    }

    @Test
    void conversaoDeMedidas() {
        assertThat(EspnParser.heightCm("6' 1\"")).isEqualTo(185);
        assertThat(EspnParser.inchesToCm("75\"")).isEqualTo(191);
        assertThat(EspnParser.heightCm(null)).isNull();
    }

    private static SourceFight fight(Winner w) {
        return new SourceFight("1", "a", "A", "b", "B", "Lightweight", 3, 1, CardSegment.MAIN, EventStatus.COMPLETED,
                w, FightMethod.DECISION, 1, 100, null);
    }
}
