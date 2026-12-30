package com.ufcprevisoes.services;

import com.ufcprevisoes.config.SyncProperties;
import com.ufcprevisoes.sources.SourceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Agenda as sincronizações (RNF-02, ADR 0005). Desligado nos testes (app.sync.enabled=false). */
@Component
public class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final SyncService syncService;
    private final SyncProperties props;

    public SyncScheduler(SyncService syncService, SyncProperties props) {
        this.syncService = syncService;
        this.props = props;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        if (props.enabled() && props.runOnStartup()) {
            Thread.ofVirtual().name("sync-startup").start(this::calendar);
        }
    }

    @Scheduled(cron = "${app.sync.calendar-cron}")
    public void calendar() {
        if (!props.enabled()) {
            return;
        }
        try {
            syncService.syncAll();
        } catch (SourceUnavailableException e) {
            log.warn("Sincronização do calendário falhou: {}", e.getMessage());
        }
    }

    @Scheduled(cron = "${app.sync.results-cron}")
    public void results() {
        if (!props.enabled()) {
            return;
        }
        try {
            syncService.syncResults();
        } catch (SourceUnavailableException e) {
            log.warn("Sincronização de resultados falhou: {}", e.getMessage());
        }
    }
}
