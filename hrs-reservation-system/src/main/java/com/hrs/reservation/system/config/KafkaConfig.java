package com.hrs.reservation.system.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.hrs.common.event.KafkaTopics;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic reservationEventsTopic() {
        return TopicBuilder.name(KafkaTopics.RESERVATION_EVENTS)
                .partitions(3)
                .replicas(1)
                .build();
    }
}