package com.ufcprevisoes.prediction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class PredictionModelTest {

    private final PredictionModel model = new PredictionModel();

    @Test
    void probabilidadesSomam100() {
        ModelOutput o = model.predict(Fighters.veteranoNocauteador(), Fighters.finalizador(), "Featherweight", 3, null);

        assertThat(o.aKo() + o.aSub() + o.aDec() + o.bKo() + o.bSub() + o.bDec()).isCloseTo(100, within(1e-9));
        double shares = 0;
        for (double s : o.finishShares()) {
            shares += s;
        }
        assertThat(shares).isCloseTo(1, within(1e-9));
        assertThat(o.usedOdds()).isFalse();
    }

    @Test
    void trocarOsLadosEspelhaAChance() {
        ModelOutput ab = model.predict(Fighters.veteranoNocauteador(), Fighters.iniciante(), "Lightweight", 3, null);
        ModelOutput ba = model.predict(Fighters.iniciante(), Fighters.veteranoNocauteador(), "Lightweight", 3, null);

        assertThat(ab.probabilityA()).isCloseTo(ba.probabilityB(), within(1e-9));
        assertThat(ab.aKo()).isCloseTo(ba.bKo(), within(1e-9));
    }

    @Test
    void lutadorMelhorEFavorito() {
        ModelOutput o = model.predict(Fighters.veteranoNocauteador(), Fighters.iniciante(), "Lightweight", 3, null);

        assertThat(o.probabilityA()).isGreaterThan(60);
    }

    @Test
    void chanceFicaEntre8e92() {
        FighterInput imbativel = new FighterInput("Campeão", 28, 200, 30, 0, 0, 25, 0, 5, 0, 20, 80.0, 70.0, 3.0, 1.0,
                java.util.List.of("W", "W", "W"));
        ModelOutput o = model.predict(imbativel, Fighters.iniciante(), "Heavyweight", 3, null);

        assertThat(o.probabilityA()).isLessThanOrEqualTo(92.0 + 1e-9);
    }

    @Test
    void oddsPesam65PorCento() {
        ModelOutput semOdds = model.predict(Fighters.veteranoNocauteador(), Fighters.finalizador(), "Middleweight", 3, null);
        ModelOutput comOdds = model.predict(Fighters.veteranoNocauteador(), Fighters.finalizador(), "Middleweight", 3, 0.30);

        double esperado = 0.65 * 0.30 + 0.35 * semOdds.statsProbabilityA();
        assertThat(comOdds.probabilityA() / 100).isCloseTo(esperado, within(1e-9));
        assertThat(comOdds.usedOdds()).isTrue();
    }

    @Test
    void finalizadorTemMaisChanceDeFinalizacao() {
        ModelOutput o = model.predict(Fighters.veteranoNocauteador(), Fighters.finalizador(), "Middleweight", 3, null);

        double shareSubB = o.bSub() / o.probabilityB();
        double shareSubA = o.aSub() / o.probabilityA();
        assertThat(shareSubB).isGreaterThan(shareSubA);
        assertThat(o.aKo() / o.probabilityA()).isGreaterThan(o.bKo() / o.probabilityB());
    }

    @Test
    void pesoPesadoTemMaisNocauteQuePesoMosca() {
        double[] pesado = model.methodShares(Fighters.iniciante(), Fighters.iniciante(), "Heavyweight");
        double[] mosca = model.methodShares(Fighters.iniciante(), Fighters.iniciante(), "Flyweight");

        assertThat(pesado[0]).isGreaterThan(mosca[0]);
    }

    @Test
    void lutaDe5RoundsTem5FracoesDeTermino() {
        assertThat(model.finishShares("Featherweight", 5)).hasSize(5);
        assertThat(model.finishShares("Featherweight", 3)).hasSize(3);
    }
}
