package com.devpulse.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class BuildEvent implements Serializable {
    private Long buildId;
    private String pipelineName;
    private String engineerName;
    private String branch;
    private String commitHash;
    private BuildStatus status;
    private Long durationSeconds;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private long publishedAtEpochMs;

    public BuildEvent() {}

    public BuildEvent(Build build) {
        this.buildId = build.getId();
        this.pipelineName = build.getPipelineName();
        this.engineerName = build.getEngineerName();
        this.branch = build.getBranch();
        this.commitHash = build.getCommitHash();
        this.status = build.getStatus();
        this.durationSeconds = build.getDurationSeconds();
        this.startedAt = build.getStartedAt();
        this.finishedAt = build.getFinishedAt();
        this.publishedAtEpochMs = System.currentTimeMillis();
    }

    public Long getBuildId() { return buildId; }
    public String getPipelineName() { return pipelineName; }
    public String getEngineerName() { return engineerName; }
    public String getBranch() { return branch; }
    public String getCommitHash() { return commitHash; }
    public BuildStatus getStatus() { return status; }
    public Long getDurationSeconds() { return durationSeconds; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getFinishedAt() { return finishedAt; }
    public long getPublishedAtEpochMs() { return publishedAtEpochMs; }

    public void setBuildId(Long v) { buildId = v; }
    public void setPipelineName(String v) { pipelineName = v; }
    public void setEngineerName(String v) { engineerName = v; }
    public void setBranch(String v) { branch = v; }
    public void setCommitHash(String v) { commitHash = v; }
    public void setStatus(BuildStatus v) { status = v; }
    public void setDurationSeconds(Long v) { durationSeconds = v; }
    public void setStartedAt(LocalDateTime v) { startedAt = v; }
    public void setFinishedAt(LocalDateTime v) { finishedAt = v; }
    public void setPublishedAtEpochMs(long v) { publishedAtEpochMs = v; }
}
