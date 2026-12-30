package com.ufcprevisoes.sources;

import java.io.IOException;
import java.io.InputStream;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Lê as respostas reais da ESPN salvas em src/test/resources/espn/. */
public final class EspnFixtures {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private EspnFixtures() {
    }

    public static JsonNode load(String name) {
        try (InputStream in = EspnFixtures.class.getResourceAsStream("/espn/" + name)) {
            if (in == null) {
                throw new IllegalArgumentException("Fixture não encontrada: " + name);
            }
            return MAPPER.readTree(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
