package com.devpulse.controller;

import com.devpulse.dto.DashboardStats;
import com.devpulse.service.BuildService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final BuildService service;

    public DashboardController(BuildService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return service.stats();
    }
}
