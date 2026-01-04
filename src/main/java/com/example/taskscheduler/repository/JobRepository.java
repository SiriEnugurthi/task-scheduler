package com.example.taskscheduler.repository;

import com.example.taskscheduler.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    java.util.Optional<Job> findByIdempotencyKey(String idempotencyKey);
}
