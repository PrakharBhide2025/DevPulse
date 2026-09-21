package com.devpulse.dto;

public record DashboardStats(
        long totalBuilds,
        long successfulBuilds,
        long failedBuilds,
        long runningBuilds,
        double successRate,
        double averageDurationSeconds
) {}
