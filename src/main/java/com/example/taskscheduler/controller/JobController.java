package com.example.taskscheduler.controller;

import com.example.taskscheduler.dto.JobRequest;
import com.example.taskscheduler.dto.JobResponse;
import com.example.taskscheduler.model.JobEntity;
import com.example.taskscheduler.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> submitJob(@RequestBody JobRequest request) {
        JobEntity savedJob = jobService.submitJob(request);
        JobResponse response = new JobResponse(savedJob.getId(), savedJob.getStatus(), "Job submitted successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Iterable<JobEntity>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobStatus(@PathVariable("id") Long id) {
        Optional<JobEntity> jobOpt = jobService.getJobStatus(id);
        if (jobOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        JobEntity job = jobOpt.get();
        JobResponse response = new JobResponse(job.getId(), job.getStatus(), "Details: " + job.getResultMessage());
        return ResponseEntity.ok(response);
    }
}
