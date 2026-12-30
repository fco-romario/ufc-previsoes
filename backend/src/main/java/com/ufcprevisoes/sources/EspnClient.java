package com.ufcprevisoes.sources;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Cliente HTTP da ESPN: timeout, limite de requisições por segundo e User-Agent genérico (RNF-03). */
@Component
public class EspnClient {

    private static final Logger log = LoggerFactory.getLogger(EspnClient.class);

    private final RestClient restClient;
    private final ObjectMapper mapper;
    private final long minIntervalMillis;
    private long lastRequestAt;

    public EspnClient(EspnProperties props, ObjectMapper mapper) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(props.timeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(props.timeoutSeconds()));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("User-Agent", "ufc-previsoes/1.0")
                .defaultHeader("Accept", "application/json")
                .build();
        this.mapper = mapper;
        this.minIntervalMillis = 1000L / Math.max(1, props.maxRequestsPerSecond());
    }

    public JsonNode get(String url) {
        throttle();
        try {
            log.debug("GET {}", url);
            String body = restClient.get().uri(url).retrieve().body(String.class);
            return mapper.readTree(body == null ? "{}" : body);
        } catch (RestClientException | JacksonException e) {
            throw new SourceUnavailableException("Falha ao consultar a ESPN: " + url, e);
        }
    }

    private synchronized void throttle() {
        long wait = lastRequestAt + minIntervalMillis - System.currentTimeMillis();
        if (wait > 0) {
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        lastRequestAt = System.currentTimeMillis();
    }
}
