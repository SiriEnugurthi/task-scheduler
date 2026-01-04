package com.example.taskscheduler.queue.impl;

import com.example.taskscheduler.config.RabbitMQConfig;
import com.example.taskscheduler.queue.JobQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQJobQueue implements JobQueue {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void enqueue(Long jobId, int priority) {
        String routingKey = getRoutingKey(priority);
        log.info("Publishing Job {} to Exchange {} with Key {}", jobId, RabbitMQConfig.EXCHANGE_NAME, routingKey);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, jobId);
    }

    @Override
    public Long dequeue() {
        // Not used in Push Model (RabbitListener)
        throw new UnsupportedOperationException(
                "Dequeue is not supported in RabbitMQ Push Model. Use @RabbitListener instead.");
    }

    @Override
    public void clear() {
        // Not easily supported in RabbitMQ without administrative API
        log.warn("Clear queue requested but not supported in RabbitMQ implementation");
    }

    private String getRoutingKey(int priority) {
        if (priority >= 3) {
            return RabbitMQConfig.ROUTING_KEY_HIGH;
        } else if (priority == 2) {
            return RabbitMQConfig.ROUTING_KEY_MEDIUM;
        } else {
            return RabbitMQConfig.ROUTING_KEY_LOW;
        }
    }
}
