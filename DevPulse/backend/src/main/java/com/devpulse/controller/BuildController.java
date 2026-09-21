package com.devpulse.controller;

import com.devpulse.dto.BuildRequest;
import com.devpulse.model.Build;
import com.devpulse.service.BuildService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/builds")
@CrossOrigin(origins = "*")
public class BuildController {

    private final BuildService service;

    public BuildController(BuildService service) {
        this.service = service;
    }

    @PostMapping
    public Build create(@RequestBody BuildRequest request) {
        return service.createBuild(request);
    }

    @GetMapping
    public List<Build> recent() {
        return service.recentBuilds();
    }
}
