package com.example.taskscheduler.dto;

public class JobRequest {
    private String taskType;
    private String payload;

    public JobRequest() {}

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
}
