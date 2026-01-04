package com.example.taskscheduler.queue;

public interface JobQueue {
    void enqueue(Long jobId, int priority);

    Long dequeue();

    void clear();
}
