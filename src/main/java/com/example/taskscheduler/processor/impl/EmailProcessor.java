package com.example.taskscheduler.processor.impl;

import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.processor.JobProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("EMAIL")
public class EmailProcessor implements JobProcessor {

    @Override
    public void process(Job job) throws Exception {
        // Fast simulation (50ms) to allow high throughput demos
        log.info("Sending Email to: {}", job.getPayload());
        Thread.sleep(50);
        job.setResult("Sent");
    }
}
