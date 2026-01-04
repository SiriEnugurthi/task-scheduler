package com.example.taskscheduler.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MetricsResponse {
    private long totalJobs;
    private long completedJobs;
    private long failedJobs;
    private long runningJobs;
    private double avgExecutionTimeMs;
}
