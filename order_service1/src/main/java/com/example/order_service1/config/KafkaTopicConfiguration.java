package com.example.order_service1.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {

    @Bean
    public NewTopic orderCreatedTopic(@Value("${app.kafka.topics.order-created}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryResultTopic(@Value("${app.kafka.topics.inventory-result}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }
}
