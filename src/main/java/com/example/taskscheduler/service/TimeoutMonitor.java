package com.example.taskscheduler.service;

import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimeoutMonitor {

    private final JobRepository jobRepository;

    // Run every minute
    @Scheduled(fixedRate = 60000)
    public void checkTimeouts() {
        log.debug("Checking for timed-out jobs...");

        List<Job> runningJobs = jobRepository.findAll().stream()
                .filter(job -> job.getStatus() == JobStatus.RUNNING)
                .toList();

        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);

        for (Job job : runningJobs) {
            if (job.getStartedAt() != null && job.getStartedAt().isBefore(threshold)) {
                log.warn("Job {} timed out! (Started: {})", job.getId(), job.getStartedAt());

                job.setStatus(JobStatus.FAILED);
                job.setResult("TIMEOUT: Execution exceeded 5 minutes.");
                job.setCompletedAt(LocalDateTime.now());
                jobRepository.save(job);
            }
        }
    }
}
