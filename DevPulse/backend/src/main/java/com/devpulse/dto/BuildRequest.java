package com.devpulse.dto;

import com.devpulse.model.BuildStatus;
import java.time.LocalDateTime;

public record BuildRequest(
        String pipelineName,
        String engineerName,
        String branch,
        String commitHash,
        BuildStatus status,
        Long durationSeconds,
        LocalDateTime startedAt,
        LocalDateTime finishedAt
) {}
