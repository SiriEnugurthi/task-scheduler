package com.example.taskscheduler.service;

import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final com.example.taskscheduler.queue.JobQueue jobQueue;
    private final org.springframework.scheduling.TaskScheduler taskScheduler;

    public Job submitJob(String payload, int priority, String type, String idempotencyKey, long delaySeconds) {
        // 1. Idempotency Check
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            Optional<Job> existingJob = jobRepository.findByIdempotencyKey(idempotencyKey);
            if (existingJob.isPresent()) {
                return existingJob.get();
            }
        }

        Job job = new Job();
        job.setPayload(payload);
        job.setPriority(priority);
        job.setStatus(JobStatus.QUEUED);
        job.setAttemptCount(0);
        job.setIdempotencyKey(idempotencyKey);

        try {
            job.setType(type != null ? com.example.taskscheduler.model.JobType.valueOf(type.toUpperCase())
                    : com.example.taskscheduler.model.JobType.DEFAULT);
        } catch (IllegalArgumentException e) {
            job.setType(com.example.taskscheduler.model.JobType.DEFAULT);
        }

        Job savedJob = jobRepository.save(job);

        // 2. Scheduled / Delayed Execution
        if (delaySeconds > 0) {
            taskScheduler.schedule(() -> {
                jobQueue.enqueue(savedJob.getId(), priority);
            }, java.util.Objects.requireNonNull(java.time.Instant.now().plusSeconds(delaySeconds)));
        } else {
            // Immediate Execution
            jobQueue.enqueue(savedJob.getId(), priority);
        }

        return savedJob;
    }

    public Optional<Job> getJob(@org.springframework.lang.NonNull Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public void deleteAllJobs() {
        jobRepository.deleteAll();
        jobQueue.clear();
    }
}
