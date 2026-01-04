package com.example.taskscheduler.controller;

import com.example.taskscheduler.dto.JobRequest;
import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<Job> submitJob(@RequestBody JobRequest request) {
        Job job = jobService.submitJob(request.getPayload(), request.getPriority(), request.getType(),
                request.getIdempotencyKey(), request.getDelaySeconds());
        return ResponseEntity.ok(job);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJob(@PathVariable @org.springframework.lang.NonNull Long id) {
        return jobService.getJob(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @DeleteMapping
    public ResponseEntity<Void> resetSystem() {
        jobService.deleteAllJobs();
        return ResponseEntity.noContent().build();
    }
}
