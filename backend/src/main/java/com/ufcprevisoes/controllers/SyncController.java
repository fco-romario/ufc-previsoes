package com.ufcprevisoes.controllers;

import com.ufcprevisoes.dtos.SyncSummaryDto;
import com.ufcprevisoes.services.SyncService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sincronização manual. Desligada em produção (RNF-11). */
@RestController
@ConditionalOnProperty(name = "app.sync.manual-endpoint", havingValue = "true", matchIfMissing = true)
@RequestMapping("/api/sync")
public class SyncController {

    private final SyncService service;

    public SyncController(SyncService service) {
        this.service = service;
    }

    @PostMapping
    public SyncSummaryDto sync() {
        return service.syncAll();
    }
}
