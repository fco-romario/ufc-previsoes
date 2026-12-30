package com.ufcprevisoes.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ufcprevisoes.support.TestSourceConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** RNF-11: em produção a sincronização manual não existe. */
@SpringBootTest(properties = "app.sync.manual-endpoint=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestSourceConfig.class)
class SyncDisabledIT {

    @Autowired MockMvc mvc;

    @Test
    void syncManualDesligadoDevolve404() throws Exception {
        mvc.perform(post("/api/sync")).andExpect(status().isNotFound());
    }
}
