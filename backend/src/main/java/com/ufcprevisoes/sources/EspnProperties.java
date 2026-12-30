package com.ufcprevisoes.sources;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.espn")
public record EspnProperties(
        String siteUrl,
        String coreUrl,
        String athleteUrl,
        int timeoutSeconds,
        int maxRequestsPerSecond) {
}
