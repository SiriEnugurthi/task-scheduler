package com.example.taskscheduler.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "job.exchange";
    public static final String QUEUE_HIGH = "job.queue.high";
    public static final String QUEUE_MEDIUM = "job.queue.medium";
    public static final String QUEUE_LOW = "job.queue.low";
    public static final String QUEUE_DLQ = "job.queue.dlq";

    // Routing keys
    public static final String ROUTING_KEY_HIGH = "job.priority.high";
    public static final String ROUTING_KEY_MEDIUM = "job.priority.medium";
    public static final String ROUTING_KEY_LOW = "job.priority.low";

    @Bean
    public TopicExchange jobExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue dlq() {
        return QueueBuilder.durable(QUEUE_DLQ).build();
    }

    @Bean
    public Queue highPriorityQueue() {
        return QueueBuilder.durable(QUEUE_HIGH)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", QUEUE_DLQ)
                .build();
    }

    @Bean
    public Queue mediumPriorityQueue() {
        return QueueBuilder.durable(QUEUE_MEDIUM)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", QUEUE_DLQ)
                .build();
    }

    @Bean
    public Queue lowPriorityQueue() {
        return QueueBuilder.durable(QUEUE_LOW)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", QUEUE_DLQ)
                .build();
    }

    @Bean
    public Binding bindingHigh(TopicExchange jobExchange, Queue highPriorityQueue) {
        return BindingBuilder.bind(highPriorityQueue).to(jobExchange).with(ROUTING_KEY_HIGH);
    }

    @Bean
    public Binding bindingMedium(TopicExchange jobExchange, Queue mediumPriorityQueue) {
        return BindingBuilder.bind(mediumPriorityQueue).to(jobExchange).with(ROUTING_KEY_MEDIUM);
    }

    @Bean
    public Binding bindingLow(TopicExchange jobExchange, Queue lowPriorityQueue) {
        return BindingBuilder.bind(lowPriorityQueue).to(jobExchange).with(ROUTING_KEY_LOW);
    }
}
