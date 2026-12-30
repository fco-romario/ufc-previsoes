package com.ufcprevisoes.controllers;

import com.ufcprevisoes.dtos.PerformanceDto;
import com.ufcprevisoes.services.EvaluationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    private final EvaluationService service;

    public PerformanceController(EvaluationService service) {
        this.service = service;
    }

    @GetMapping
    public PerformanceDto performance() {
        return service.performance();
    }
}
