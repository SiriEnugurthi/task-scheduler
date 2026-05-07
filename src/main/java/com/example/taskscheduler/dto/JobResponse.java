package com.example.taskscheduler.dto;

import com.example.taskscheduler.model.JobStatus;

public class JobResponse {
    private Long jobId;
    private JobStatus status;
    private String message;

    public JobResponse() {}

    public JobResponse(Long jobId, JobStatus status, String message) {
        this.jobId = jobId;
        this.status = status;
        this.message = message;
    }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
