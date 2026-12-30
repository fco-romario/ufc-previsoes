package com.ufcprevisoes.sources;

import com.ufcprevisoes.entities.CardSegment;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;

/**
 * Converte o JSON da ESPN nos records de {@code sources}. Funções puras, testadas com respostas reais
 * salvas em {@code src/test/resources/espn/}.
 */
public final class EspnParser {

    private static final Pattern EVENT_ID = Pattern.compile("/events/(\\d+)");
    private static final Pattern UID_EVENT = Pattern.compile("~e:(\\d+)");
    private static final Pattern UID_COMPETITION = Pattern.compile("~c:(\\d+)");
    private static final Pattern FEET_INCHES = Pattern.compile("(\\d+)'\\s*(\\d+)");
    private static final Pattern NUMBER = Pattern.compile("-?\\d+(?:\\.\\d+)?");

    private EspnParser() {
    }

    // ------------------------------------------------------------------ calendário e eventos

    /** Entradas do calendário do scoreboard (próximos eventos). */
    public static List<SourceEventRef> calendar(JsonNode scoreboard) {
        List<SourceEventRef> refs = new ArrayList<>();
        for (JsonNode league : scoreboard.path("leagues")) {
            for (JsonNode entry : league.path("calendar")) {
                String ref = entry.path("event").path("$ref").asString("");
                Matcher m = EVENT_ID.matcher(ref);
                Instant start = instant(entry.path("startDate").asString(null));
                if (m.find() && start != null) {
                    refs.add(new SourceEventRef(m.group(1), entry.path("label").asString(""), start));
                }
            }
        }
        return refs;
    }

    /** Evento do scoreboard com o id pedido (sem ordem no card nem método de vitória: ver {@link #applyCompetitionDetails}). */
    public static Optional<SourceEvent> event(JsonNode scoreboard, String externalId) {
        for (JsonNode e : scoreboard.path("events")) {
            if (externalId.equals(e.path("id").asString())) {
                return Optional.of(toEvent(e));
            }
        }
        return Optional.empty();
    }

    private static SourceEvent toEvent(JsonNode e) {
        List<SourceFight> fights = new ArrayList<>();
        JsonNode comps = e.path("competitions");
        int total = comps.size();
        int index = 0;
        String venue = null;
        for (JsonNode c : comps) {
            index++;
            if (venue == null) {
                venue = venue(c.path("venue"));
            }
            SourceFight f = toFight(c, total - index + 1);
            if (f != null) {
                fights.add(f);
            }
        }
        return new SourceEvent(
                e.path("id").asString(),
                e.path("name").asString(""),
                instant(e.path("date").asString(null)),
                venue,
                status(e.path("status").path("type")),
                fights);
    }

    private static SourceFight toFight(JsonNode c, int fallbackOrder) {
        JsonNode a = null;
        JsonNode b = null;
        for (JsonNode comp : c.path("competitors")) {
            if (comp.path("order").asInt() == 1 && a == null) {
                a = comp;
            } else {
                b = comp;
            }
        }
        if (a == null || b == null) {
            return null;
        }
        JsonNode statusNode = c.path("status");
        EventStatus status = status(statusNode.path("type"));
        Winner winner = null;
        Integer endRound = null;
        Integer endClock = null;
        if (status == EventStatus.COMPLETED) {
            if (a.path("winner").asBoolean(false)) {
                winner = Winner.A;
            } else if (b.path("winner").asBoolean(false)) {
                winner = Winner.B;
            } else {
                winner = Winner.DRAW;
            }
            endRound = statusNode.path("period").isMissingNode() ? null : statusNode.path("period").asInt();
            endClock = statusNode.path("clock").isMissingNode() ? null : (int) Math.round(statusNode.path("clock").asDouble());
        }
        int rounds = c.path("format").path("regulation").path("periods").asInt(3);
        return new SourceFight(
                c.path("id").asString(),
                a.path("id").asString(),
                a.path("athlete").path("fullName").asString(""),
                b.path("id").asString(),
                b.path("athlete").path("fullName").asString(""),
                c.path("type").path("abbreviation").asString(null),
                rounds,
                fallbackOrder,
                fallbackOrder <= 5 ? CardSegment.MAIN : CardSegment.PRELIMS,
                status,
                winner,
                winner == null ? null : FightMethod.DECISION,
                endRound,
                endClock,
                null);
    }

    /** Completa a luta com ordem no card e segmento (competição do core API). */
    public static SourceFight applyCompetitionDetails(SourceFight f, JsonNode competition) {
        int order = competition.path("matchNumber").asInt(f.boutOrder());
        String segment = competition.path("cardSegment").path("name").asString("");
        CardSegment cardSegment = segment.isBlank() ? f.cardSegment()
                : segment.toLowerCase().startsWith("main") ? CardSegment.MAIN : CardSegment.PRELIMS;
        return new SourceFight(f.externalId(), f.fighterAId(), f.fighterAName(), f.fighterBId(), f.fighterBName(),
                f.weightClass(), f.scheduledRounds(), order, cardSegment, f.status(), f.winner(), f.method(),
                f.endRound(), f.endClockSeconds(), f.oddsProbabilityA());
    }

    /** Completa a luta encerrada com o método (status do core API). Empate e sem resultado também vêm daqui. */
    public static SourceFight applyResult(SourceFight f, JsonNode status) {
        String name = status.path("result").path("name").asString("").toLowerCase();
        if (name.isBlank()) {
            return f;
        }
        Winner winner = f.winner();
        FightMethod method;
        if (name.contains("no-contest") || name.contains("nocontest") || name.contains("no contest")) {
            winner = Winner.NO_CONTEST;
            method = FightMethod.OTHER;
        } else if (name.contains("draw")) {
            winner = Winner.DRAW;
            method = FightMethod.DECISION;
        } else if (name.startsWith("kotko") || name.startsWith("ko") || name.contains("tko")) {
            method = FightMethod.KO_TKO;
        } else if (name.startsWith("submission")) {
            method = FightMethod.SUBMISSION;
        } else if (name.startsWith("decision")) {
            method = FightMethod.DECISION;
        } else {
            method = FightMethod.OTHER;
        }
        return new SourceFight(f.externalId(), f.fighterAId(), f.fighterAName(), f.fighterBId(), f.fighterBName(),
                f.weightClass(), f.scheduledRounds(), f.boutOrder(), f.cardSegment(), f.status(), winner, method,
                f.endRound(), f.endClockSeconds(), f.oddsProbabilityA());
    }

    /**
     * Chance de vitória de A pelas odds (moneyline), sem a margem da casa.
     * Na ESPN, {@code homeAthleteOdds} é o competidor de ordem 1 (A).
     */
    public static Optional<Double> oddsProbabilityA(JsonNode odds) {
        for (JsonNode item : odds.path("items")) {
            JsonNode home = item.path("homeAthleteOdds").path("moneyLine");
            JsonNode away = item.path("awayAthleteOdds").path("moneyLine");
            if (home.isNumber() && away.isNumber()) {
                double pa = implied(home.asDouble());
                double pb = implied(away.asDouble());
                if (pa + pb > 0) {
                    return Optional.of(pa / (pa + pb));
                }
            }
        }
        return Optional.empty();
    }

    static double implied(double american) {
        return american < 0 ? -american / (-american + 100) : 100 / (american + 100);
    }

    public static SourceFight withOdds(SourceFight f, Double oddsA) {
        return new SourceFight(f.externalId(), f.fighterAId(), f.fighterAName(), f.fighterBId(), f.fighterBName(),
                f.weightClass(), f.scheduledRounds(), f.boutOrder(), f.cardSegment(), f.status(), f.winner(), f.method(),
                f.endRound(), f.endClockSeconds(), oddsA);
    }

    // ------------------------------------------------------------------ lutador

    /** Perfil + estatísticas por luta. As últimas lutas vêm de {@link #recentFightRefs} e são montadas à parte. */
    public static SourceFighter fighter(JsonNode profile, JsonNode stats, List<RecentResult> recent) {
        JsonNode a = profile.path("athlete");
        int[] wld = {0, 0, 0};
        int[] ko = {0, 0};
        int[] sub = {0, 0};
        for (JsonNode s : a.path("statsSummary").path("statistics")) {
            String name = s.path("name").asString("");
            int[] values = numbers(s.path("displayValue").asString(""));
            switch (name) {
                case "wins-losses-draws" -> copy(values, wld);
                case "tkos-tkoLosses" -> copy(values, ko);
                case "submissions-submissionLosses" -> copy(values, sub);
                default -> { }
            }
        }
        StatsAverages avg = statsAverages(stats);
        return new SourceFighter(
                a.path("id").asString(),
                a.path("displayName").asString(a.path("fullName").asString("")),
                blankToNull(a.path("nickname").asString(null)),
                blankToNull(a.path("citizenship").asString(null)),
                blankToNull(a.path("headshot").path("href").asString(null)),
                blankToNull(a.path("stance").path("text").asString(null)),
                blankToNull(a.path("weightClass").path("text").asString(null)),
                a.path("age").isNumber() ? a.path("age").asInt() : null,
                heightCm(a.path("displayHeight").asString(null)),
                inchesToCm(a.path("displayReach").asString(null)),
                wld[0], wld[1], wld[2],
                ko[0], ko[1], sub[0], sub[1],
                avg.fights, avg.sigLanded, avg.sigAccuracy, avg.knockdowns, avg.takedowns, avg.takedownAccuracy,
                avg.subAttempts,
                recent);
    }

    /** Ids (evento, competição) das lutas passadas do lutador, da mais recente para a mais antiga. */
    public static List<String[]> recentFightRefs(JsonNode overview, int limit) {
        List<String[]> refs = new ArrayList<>();
        for (JsonNode uid : overview.path("fightHistory")) {
            Matcher e = UID_EVENT.matcher(uid.asString(""));
            Matcher c = UID_COMPETITION.matcher(uid.asString(""));
            if (e.find() && c.find()) {
                refs.add(new String[] {e.group(1), c.group(1)});
            }
            if (refs.size() >= limit) {
                break;
            }
        }
        return refs;
    }

    /** Resultado de uma luta passada, do ponto de vista do lutador {@code athleteId}. */
    public static RecentResult recentResult(JsonNode competition, JsonNode status, String athleteId, String opponentName) {
        String result = "NC";
        boolean anyWinner = false;
        for (JsonNode c : competition.path("competitors")) {
            if (c.path("winner").asBoolean(false)) {
                anyWinner = true;
                result = athleteId.equals(c.path("id").asString()) ? "W" : "L";
            }
        }
        String name = status.path("result").path("name").asString("").toLowerCase();
        if (!anyWinner) {
            result = name.contains("draw") ? "D" : "NC";
        }
        String method = blankToNull(status.path("result").path("displayName").asString(null));
        String date = competition.path("date").asString("");
        return new RecentResult(result, opponentName, method, date.length() >= 10 ? date.substring(0, 10) : null);
    }

    /** Id do adversário numa competição. */
    public static Optional<String> opponentId(JsonNode competition, String athleteId) {
        for (JsonNode c : competition.path("competitors")) {
            String id = c.path("id").asString("");
            if (!id.isBlank() && !id.equals(athleteId)) {
                return Optional.of(id);
            }
        }
        return Optional.empty();
    }

    private record StatsAverages(int fights, Double sigLanded, Double sigAccuracy, Double knockdowns,
                                 Double takedowns, Double takedownAccuracy, Double subAttempts) {
    }

    /**
     * Médias por luta a partir da tabela de estatísticas da ESPN (categorias striking, Clinch e Ground).
     * A ESPN traz linhas zeradas para lutas sem estatística (eventos antigos ou fora do UFC); só contam as
     * lutas com tentativas de golpes significativos, identificadas pelo eventId.
     */
    static StatsAverages statsAverages(JsonNode stats) {
        double sigLanded = 0, sigAttempted = 0, kd = 0, tdLanded = 0, tdAttempted = 0, subAtt = 0;
        java.util.Set<String> withData = new java.util.HashSet<>();
        for (JsonNode cat : stats.path("categories")) {
            List<String> labels = labels(cat);
            int ssl = labels.indexOf("SSL"), ssa = labels.indexOf("SSA"), kdi = labels.indexOf("KD");
            if (ssa < 0) {
                continue;
            }
            for (JsonNode row : cat.path("statistics")) {
                JsonNode values = row.path("stats");
                if (value(values, ssa) > 0) {
                    withData.add(row.path("eventId").asString(""));
                    sigLanded += value(values, ssl);
                    sigAttempted += value(values, ssa);
                    kd += value(values, kdi);
                }
            }
        }
        for (JsonNode cat : stats.path("categories")) {
            List<String> labels = labels(cat);
            int tdl = labels.indexOf("TDL"), tda = labels.indexOf("TDA"), sm = labels.indexOf("SM");
            for (JsonNode row : cat.path("statistics")) {
                if (!withData.contains(row.path("eventId").asString(""))) {
                    continue;
                }
                JsonNode values = row.path("stats");
                tdLanded += value(values, tdl);
                tdAttempted += value(values, tda);
                subAtt += value(values, sm);
            }
        }
        int fights = withData.size();
        if (fights == 0) {
            return new StatsAverages(0, null, null, null, null, null, null);
        }
        return new StatsAverages(
                fights,
                round1(sigLanded / fights),
                sigAttempted > 0 ? round1(100 * sigLanded / sigAttempted) : null,
                round2(kd / fights),
                round2(tdLanded / fights),
                tdAttempted > 0 ? round1(100 * tdLanded / tdAttempted) : null,
                round2(subAtt / fights));
    }

    // ------------------------------------------------------------------ utilitários

    private static List<String> labels(JsonNode category) {
        List<String> labels = new ArrayList<>();
        category.path("labels").forEach(l -> labels.add(l.asString("").trim()));
        return labels;
    }

    static EventStatus status(JsonNode type) {
        String name = type.path("name").asString("");
        if (name.contains("CANCELED") || name.contains("POSTPONED")) {
            return EventStatus.CANCELED;
        }
        if (type.path("completed").asBoolean(false) || "post".equals(type.path("state").asString())) {
            return EventStatus.COMPLETED;
        }
        if ("in".equals(type.path("state").asString())) {
            return EventStatus.IN_PROGRESS;
        }
        return EventStatus.SCHEDULED;
    }

    private static String venue(JsonNode v) {
        if (v.isMissingNode()) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        for (String s : new String[] {v.path("fullName").asString(""), v.path("address").path("city").asString(""),
                v.path("address").path("state").asString(""), v.path("address").path("country").asString("")}) {
            if (!s.isBlank()) {
                parts.add(s);
            }
        }
        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    static Integer heightCm(String display) {
        if (display == null) {
            return null;
        }
        Matcher m = FEET_INCHES.matcher(display);
        if (m.find()) {
            return (int) Math.round((Integer.parseInt(m.group(1)) * 12 + Integer.parseInt(m.group(2))) * 2.54);
        }
        return inchesToCm(display);
    }

    static Integer inchesToCm(String display) {
        if (display == null) {
            return null;
        }
        Matcher m = NUMBER.matcher(display);
        return m.find() ? (int) Math.round(Double.parseDouble(m.group()) * 2.54) : null;
    }

    private static double value(JsonNode values, int index) {
        if (index < 0 || index >= values.size()) {
            return 0;
        }
        Matcher m = NUMBER.matcher(values.get(index).asString(""));
        return m.find() ? Double.parseDouble(m.group()) : 0;
    }

    private static int[] numbers(String s) {
        return NUMBER.matcher(s).results().mapToInt(r -> (int) Double.parseDouble(r.group())).map(Math::abs).toArray();
    }

    private static void copy(int[] from, int[] to) {
        System.arraycopy(from, 0, to, 0, Math.min(from.length, to.length));
    }

    private static Instant instant(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            // a ESPN usa "2027-01-16T22:00Z" (sem segundos)
            return Instant.parse(s.length() == 17 ? s.replace("Z", ":00Z") : s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private static Double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    private static Double round2(double v) {
        return Math.round(v * 100) / 100.0;
    }
}
