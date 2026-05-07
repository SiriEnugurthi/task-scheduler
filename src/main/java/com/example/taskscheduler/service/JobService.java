package com.example.taskscheduler.service;

import com.example.taskscheduler.config.RabbitMQConfig;
import com.example.taskscheduler.dto.JobRequest;
import com.example.taskscheduler.model.JobEntity;
import com.example.taskscheduler.model.JobStatus;
import com.example.taskscheduler.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);
    private final JobRepository jobRepository;
    private final RabbitTemplate rabbitTemplate;

    public JobService(JobRepository jobRepository, RabbitTemplate rabbitTemplate) {
        this.jobRepository = jobRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public JobEntity submitJob(JobRequest request) {
        JobEntity job = new JobEntity();
        job.setTaskType(request.getTaskType());
        job.setPayload(request.getPayload());
        job.setStatus(JobStatus.PENDING);
        job = jobRepository.save(job);

        log.info("Job submitted and saved to DB. ID: {}", job.getId());

        // Send job ID to RabbitMQ queue
        rabbitTemplate.convertAndSend(RabbitMQConfig.TASK_EXCHANGE, RabbitMQConfig.TASK_ROUTING_KEY, job.getId().toString());
        log.info("Job ID {} published to queue", job.getId());

        return job;
    }

    public Optional<JobEntity> getJobStatus(Long id) {
        return jobRepository.findById(id);
    }

    public Iterable<JobEntity> getAllJobs() {
        return jobRepository.findAll();
    }
}
