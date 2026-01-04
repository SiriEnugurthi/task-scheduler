package com.example.taskscheduler.service;

import com.example.taskscheduler.dto.MetricsResponse;
import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final JobRepository jobRepository;

    public MetricsResponse getMetrics() {
        List<Job> allJobs = jobRepository.findAll();

        long completed = allJobs.stream().filter(j -> j.getStatus() == JobStatus.COMPLETED).count();
        long failed = allJobs.stream().filter(j -> j.getStatus() == JobStatus.FAILED).count();
        long running = allJobs.stream().filter(j -> j.getStatus() == JobStatus.RUNNING).count();

        double avgTime = allJobs.stream()
                .filter(j -> j.getStatus() == JobStatus.COMPLETED && j.getStartedAt() != null
                        && j.getCompletedAt() != null)
                .mapToLong(j -> Duration.between(j.getStartedAt(), j.getCompletedAt()).toMillis())
                .average()
                .orElse(0.0);

        return MetricsResponse.builder()
                .totalJobs(allJobs.size())
                .completedJobs(completed)
                .failedJobs(failed)
                .runningJobs(running)
                .avgExecutionTimeMs(avgTime)
                .build();
    }
}
