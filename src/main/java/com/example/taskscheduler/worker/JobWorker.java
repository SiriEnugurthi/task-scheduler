package com.example.taskscheduler.worker;

import com.example.taskscheduler.config.RabbitMQConfig;
import com.example.taskscheduler.model.JobEntity;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.taskscheduler.service.S3Service;
import java.util.Optional;
import java.time.LocalDateTime;

@Component
public class JobWorker {

    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);
    private final JobRepository jobRepository;
    private final S3Service s3Service;
    private static final int MAX_RETRIES = 3;

    public JobWorker(JobRepository jobRepository, S3Service s3Service) {
        this.jobRepository = jobRepository;
        this.s3Service = s3Service;
    }

    @RabbitListener(queues = RabbitMQConfig.TASK_QUEUE)
    public void processTask(String jobIdStr) {
        Long jobId = Long.parseLong(jobIdStr);
        log.info("Worker received task with Job ID: {}", jobId);

        Optional<JobEntity> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isEmpty()) {
            log.warn("Job ID {} not found in database.", jobId);
            return;
        }

        JobEntity job = jobOpt.get();
        
        try {
            job.setStatus(JobStatus.PROCESSING);
            jobRepository.save(job);

            // Simulate actual work
            simulateWork(job.getTaskType());

            // --- NEW: Generate Report and Upload to S3 ---
            String fileName = "job-report-" + jobId + "-" + System.currentTimeMillis() + ".txt";
            String reportContent = "=== JOB EXECUTION REPORT ===\n" +
                                   "Job ID: " + jobId + "\n" +
                                   "Task Type: " + job.getTaskType() + "\n" +
                                   "Executed At: " + LocalDateTime.now() + "\n" +
                                   "Status: SUCCESS\n" +
                                   "Payload: " + job.getPayload() + "\n" +
                                   "============================\n";
            
            log.info("Uploading report to S3 for Job ID: {}", jobId);
            String s3Url = s3Service.uploadReport(fileName, reportContent);
            // ---------------------------------------------

            job.setStatus(JobStatus.COMPLETED);
            job.setResultMessage("Report available at: " + s3Url);
            jobRepository.save(job);
            log.info("Job ID {} completed successfully with S3 report.", jobId);

        } catch (Exception e) {
            log.error("Error processing job ID {}: {}", jobId, e.getMessage());
            int currentRetries = job.getRetries();
            
            if (currentRetries < MAX_RETRIES) {
                job.setRetries(currentRetries + 1);
                job.setStatus(JobStatus.PENDING); // keep it pending or process again
                job.setResultMessage("Failed, will retry. Error: " + e.getMessage());
                jobRepository.save(job);
                log.info("Job ID {} marked for retry. Attemp {}/{}", jobId, job.getRetries(), MAX_RETRIES);
                
                throw new RuntimeException(e);
            } else {
                job.setStatus(JobStatus.FAILED);
                job.setResultMessage("Max retries reached. Error: " + e.getMessage());
                jobRepository.save(job);
                log.error("Job ID {} failed permanently after max retries.", jobId);
            }
        }
    }

    private void simulateWork(String taskType) throws InterruptedException {
        // Simulating different processing times based on task type
        long sleepTime = 2000; 
        if ("REPORT_GENERATION".equals(taskType)) sleepTime = 5000;
        else if ("SEND_EMAIL".equals(taskType)) sleepTime = 1000;
        else if ("ERROR_PRONE".equals(taskType)) {
             if (Math.random() > 0.5) throw new IllegalStateException("Simulated random failure");
        }
        Thread.sleep(sleepTime);
    }
}
