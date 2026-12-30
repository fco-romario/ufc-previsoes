package com.ufcprevisoes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.sync")
public record SyncProperties(
        boolean enabled,
        boolean runOnStartup,
        int upcomingEvents,
        String calendarCron,
        String resultsCron) {
}
