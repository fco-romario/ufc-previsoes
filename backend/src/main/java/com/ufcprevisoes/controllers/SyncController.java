package com.ufcprevisoes.controllers;

import com.ufcprevisoes.dtos.SyncSummaryDto;
import com.ufcprevisoes.services.SyncService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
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
