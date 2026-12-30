package com.ufcprevisoes.controllers;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ufcprevisoes.repositories.EventRepository;
import com.ufcprevisoes.support.FakeFightDataSource;
import com.ufcprevisoes.support.TestSourceConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Contrato da API (docs/specs/04-api.yaml). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestSourceConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ApiIT {

    @Autowired MockMvc mvc;
    @Autowired FakeFightDataSource source;
    @Autowired EventRepository events;

    @Test
    void syncDevolveResumo() throws Exception {
        mvc.perform(post("/api/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events", is(1)))
                .andExpect(jsonPath("$.predictions", is(2)));
    }

    @Test
    void listaProximosEventos() throws Exception {
        mvc.perform(post("/api/sync"));

        mvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("UFC Fight Night: Rodriguez vs. Garcia")))
                .andExpect(jsonPath("$[0].fightCount", is(2)))
                .andExpect(jsonPath("$[0].mainEvent", is("Yair Rodriguez x Steve Garcia")));
        mvc.perform(get("/api/events?scope=past")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void detalheTemLutasMercadosEAvaliacoesEmTexto() throws Exception {
        mvc.perform(post("/api/sync"));
        Long id = events.findByExternalId("e1").orElseThrow().getId();

        mvc.perform(get("/api/events/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fights", hasSize(2)))
                .andExpect(jsonPath("$.fights[0].fighterA.name", is("Yair Rodriguez")))
                .andExpect(jsonPath("$.fights[0].fighterA.recentResults", hasSize(1)))
                .andExpect(jsonPath("$.fights[0].prediction.frozen", is(false)))
                .andExpect(jsonPath("$.fights[0].prediction.markets[0].key", is("WINNER")))
                .andExpect(jsonPath("$.fights[0].prediction.markets[0].options[0].code", is("A")))
                .andExpect(jsonPath("$.fights[0].prediction.reasons.winner[0]", notNullValue()))
                .andExpect(jsonPath("$.fights[0].prediction.markets[?(@.key=='TOTAL_4_5')]", hasSize(1)))
                .andExpect(jsonPath("$.fights[1].prediction.markets[?(@.key=='TOTAL_4_5')]", hasSize(0)));
    }

    @Test
    void eventoInexistenteDevolve404ProblemDetails() throws Exception {
        mvc.perform(get("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title", is("Recurso não encontrado")))
                .andExpect(jsonPath("$.detail", is("Evento 999 não encontrado.")));
    }

    @Test
    void scopeInvalidoDevolve400() throws Exception {
        mvc.perform(get("/api/events?scope=xyz"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Parâmetro inválido")));
        mvc.perform(get("/api/events/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void fonteForaDoArDevolve502() throws Exception {
        source.failing = true;

        mvc.perform(post("/api/sync"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title", is("Fonte de dados indisponível")));
    }

    @Test
    void desempenhoSemDadosTemOitoMercadosZerados() throws Exception {
        mvc.perform(get("/api/performance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.evaluatedFights", is(0)))
                .andExpect(jsonPath("$.markets", hasSize(8)))
                .andExpect(jsonPath("$.markets[0].hitRate").doesNotExist());
    }
}
