package com.devpulse.repository;

import com.devpulse.model.Build;
import com.devpulse.model.BuildStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BuildRepository extends JpaRepository<Build, Long> {

    long countByStatus(BuildStatus status);

    long countByEngineerName(String engineerName);

    long countByPipelineName(String pipelineName);

    List<Build> findTop20ByOrderByStartedAtDesc();

    List<Build> findTop10ByPipelineNameOrderByStartedAtDesc(String pipelineName);

    @Query("select coalesce(avg(b.durationSeconds), 0) from Build b where b.durationSeconds is not null")
    Double averageDuration();

    @Query("select count(b) from Build b where b.status = com.devpulse.model.BuildStatus.SUCCESS")
    long successfulBuilds();

    @Query("select count(b) from Build b where b.status = com.devpulse.model.BuildStatus.FAILED")
    long failedBuilds();
}
