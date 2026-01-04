package com.example.taskscheduler.dto;

import lombok.Data;

@Data
public class JobRequest {
    private String payload;
    private int priority; // 1 = Low, 2 = Medium, 3 = High
    private String type; // Email, Image, Scrape, Default
    private String idempotencyKey; // Optional: Unique ID to prevent duplicates
    private long delaySeconds; // Optional: Delay execution
}
