package com.devpulse.service;

import com.devpulse.dto.BuildRequest;
import com.devpulse.dto.DashboardStats;
import com.devpulse.model.Build;
import com.devpulse.model.BuildEvent;
import com.devpulse.model.BuildStatus;
import com.devpulse.repository.BuildRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BuildService {

    private final BuildRepository repository;
    private final KafkaTemplate<String, BuildEvent> kafkaTemplate;

    public BuildService(BuildRepository repository,
                        KafkaTemplate<String, BuildEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Build createBuild(BuildRequest request) {
        Build build = new Build();
        build.setPipelineName(defaultValue(request.pipelineName(), "demo-pipeline"));
        build.setEngineerName(defaultValue(request.engineerName(), "Demo Engineer"));
        build.setBranch(defaultValue(request.branch(), "main"));
        build.setCommitHash(defaultValue(request.commitHash(), "local-demo"));
        build.setStatus(request.status() == null ? BuildStatus.SUCCESS : request.status());
        build.setDurationSeconds(request.durationSeconds() == null ? 60L : request.durationSeconds());
        build.setStartedAt(request.startedAt() == null ? LocalDateTime.now() : request.startedAt());
        build.setFinishedAt(request.finishedAt() == null ? LocalDateTime.now() : request.finishedAt());

        Build saved = repository.save(build);
        kafkaTemplate.send("devpulse-builds", String.valueOf(saved.getId()), new BuildEvent(saved));
        return saved;
    }

    public List<Build> recentBuilds() {
        return repository.findTop20ByOrderByStartedAtDesc();
    }

    public DashboardStats stats() {
        long total = repository.count();
        long success = repository.successfulBuilds();
        long failed = repository.failedBuilds();
        long running = repository.countByStatus(BuildStatus.RUNNING);
        double rate = total == 0 ? 0 : (success * 100.0 / total);
        Double avg = repository.averageDuration();
        return new DashboardStats(total, success, failed, running, rate, avg == null ? 0 : avg);
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
