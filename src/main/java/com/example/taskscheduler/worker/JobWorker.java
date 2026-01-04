package com.example.taskscheduler.worker;

import com.example.taskscheduler.config.RabbitMQConfig;
import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import com.example.taskscheduler.queue.JobQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobWorker {

    private final JobRepository jobRepository;
    private final java.util.Map<String, com.example.taskscheduler.processor.JobProcessor> processorMap;
    private final JobQueue jobQueue;
    private final TaskScheduler taskScheduler;
    private final org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

    private static final int MAX_RETRIES = 3;
    private final Random random = new Random();

    @RabbitListener(queues = { RabbitMQConfig.QUEUE_HIGH, RabbitMQConfig.QUEUE_MEDIUM, RabbitMQConfig.QUEUE_LOW })
    public void processJob(Long jobId) {
        log.info("Received Job ID: {}", jobId);

        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isEmpty()) {
            log.warn("Job not found ID: {}", jobId);
            return;
        }

        Job job = jobOpt.get();
        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());
        jobRepository.save(job);
        messagingTemplate.convertAndSend("/topic/jobs", job);

        try {
            // Select Processor based on JobType
            com.example.taskscheduler.processor.JobProcessor processor = processorMap.get(job.getType().name());

            if (processor != null) {
                processor.process(job);
            } else {
                // Default handling
                log.info("Processing Default Job: {} (Priority: {})", job.getId(), job.getPriority());
                Thread.sleep(2000);
                job.setResult("Completed default task");
            }

            // Simulate random failure ONLY for DEFAULT jobs, to keep demos clean
            if (job.getType() == com.example.taskscheduler.model.JobType.DEFAULT && random.nextInt(10) < 2) {
                throw new RuntimeException("Simulated Random Failure");
            }

            job.setStatus(JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);
            log.info("Job Completed: {}", job.getId());
            messagingTemplate.convertAndSend("/topic/jobs", job);

        } catch (Exception e) {
            log.error("Job Failed: {}", e.getMessage());
            handleFailure(job, e);
        }
    }

    private void handleFailure(Job job, Exception e) {
        int attempts = job.getAttemptCount() + 1;
        job.setAttemptCount(attempts);

        if (attempts <= MAX_RETRIES) {
            job.setStatus(JobStatus.QUEUED);
            jobRepository.save(job);

            // Exponential Backoff: 2^attempts * 1000 ms
            long delay = (long) Math.pow(2, attempts) * 1000;
            log.info("Retrying Job {} in {} ms (Attempt {})", job.getId(), delay, attempts);

            // Schedule re-submission to internal queue
            taskScheduler.schedule(() -> {
                jobQueue.enqueue(job.getId(), job.getPriority());
            }, java.util.Objects.requireNonNull(Instant.now().plus(java.time.Duration.ofMillis(delay))));

            messagingTemplate.convertAndSend("/topic/jobs", job);

        } else {
            job.setStatus(JobStatus.FAILED);
            jobRepository.save(job);
            log.error("Job {} exceeded max retries. Marked as FAILED.", job.getId());
            messagingTemplate.convertAndSend("/topic/jobs", job);
        }
    }
}
