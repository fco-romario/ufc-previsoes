package com.ufcprevisoes.services;

import static org.assertj.core.api.Assertions.assertThat;

import com.ufcprevisoes.entities.Event;
import com.ufcprevisoes.entities.EventStatus;
import com.ufcprevisoes.entities.Fight;
import com.ufcprevisoes.entities.FightMethod;
import com.ufcprevisoes.entities.Winner;
import org.junit.jupiter.api.Test;

class EvaluationServiceTest {

    private static Fight fight(Winner w, FightMethod m, Integer round, Integer clock) {
        Fight f = new Fight("1", new Event("e"));
        f.setStatus(EventStatus.COMPLETED);
        f.setWinner(w);
        f.setMethod(m);
        f.setEndRound(round);
        f.setEndClockSeconds(clock);
        return f;
    }

    @Test
    void nocauteNoSegundoRoundAntesDos2e30() {
        Fight f = fight(Winner.B, FightMethod.KO_TKO, 2, 100);

        assertThat(EvaluationService.actualCode("WINNER", f)).isEqualTo("B");
        assertThat(EvaluationService.actualCode("METHOD", f)).isEqualTo("B_KO");
        assertThat(EvaluationService.actualCode("TOTAL_1_5", f)).isEqualTo("UNDER");
        assertThat(EvaluationService.actualCode("TOTAL_2_5", f)).isEqualTo("UNDER");
        assertThat(EvaluationService.actualCode("DECISION", f)).isEqualTo("NO");
        assertThat(EvaluationService.actualCode("ROUND", f)).isEqualTo("B_R2");
    }

    @Test
    void nocauteNoSegundoRoundDepoisDos2e30EOver15() {
        Fight f = fight(Winner.A, FightMethod.SUBMISSION, 2, 200);

        assertThat(EvaluationService.actualCode("TOTAL_1_5", f)).isEqualTo("OVER");
        assertThat(EvaluationService.actualCode("METHOD", f)).isEqualTo("A_SUB");
    }

    @Test
    void decisaoEOverEmTodasAsLinhas() {
        Fight f = fight(Winner.A, FightMethod.DECISION, 3, 300);

        assertThat(EvaluationService.actualCode("TOTAL_2_5", f)).isEqualTo("OVER");
        assertThat(EvaluationService.actualCode("DECISION", f)).isEqualTo("YES");
        assertThat(EvaluationService.actualCode("ROUND", f)).isEqualTo("A_DEC");
    }

    @Test
    void empateNaoAvaliaVencedorMetodoNemRound() {
        Fight f = fight(Winner.DRAW, FightMethod.DECISION, 3, 300);

        assertThat(EvaluationService.actualCode("WINNER", f)).isNull();
        assertThat(EvaluationService.actualCode("METHOD", f)).isNull();
        assertThat(EvaluationService.actualCode("ROUND", f)).isNull();
        assertThat(EvaluationService.actualCode("DECISION", f)).isEqualTo("YES");
        assertThat(EvaluationService.actualCode("TOTAL_1_5", f)).isEqualTo("OVER");
    }

    @Test
    void metodoOutroNaoAvaliaMetodoNemRound() {
        Fight f = fight(Winner.A, FightMethod.OTHER, 1, 30);

        assertThat(EvaluationService.actualCode("METHOD", f)).isNull();
        assertThat(EvaluationService.actualCode("ROUND", f)).isNull();
        assertThat(EvaluationService.actualCode("WINNER", f)).isEqualTo("A");
        assertThat(EvaluationService.actualCode("HOW_ENDS", f)).isNull();
    }
}
