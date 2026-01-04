package com.example.taskscheduler.processor;

import com.example.taskscheduler.model.Job;

public interface JobProcessor {
    void process(Job job) throws Exception;
}
