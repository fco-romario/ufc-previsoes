package com.ufcprevisoes.controllers;

import com.ufcprevisoes.dtos.EventDetailDto;
import com.ufcprevisoes.dtos.EventSummaryDto;
import com.ufcprevisoes.services.EventQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventQueryService service;

    public EventController(EventQueryService service) {
        this.service = service;
    }

    @GetMapping
    public List<EventSummaryDto> list(@RequestParam(defaultValue = "upcoming") String scope) {
        return service.list(scope);
    }

    @GetMapping("/{id}")
    public EventDetailDto detail(@PathVariable Long id) {
        return service.detail(id);
    }
}
