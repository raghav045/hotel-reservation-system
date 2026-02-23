package com.hrs.customer.service.messaging.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.customer.CustomerCreatedEvent;
import com.hrs.common.event.customer.CustomerDeletedEvent;
import com.hrs.common.event.customer.CustomerUpdatedEvent;
import com.hrs.customer.service.domain.entity.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerEventPublisher {

        private final KafkaTemplate<String, String> kafkaTemplate; // ← String, String
        private final ObjectMapper objectMapper; // ← inject ObjectMapper

        public void publishCustomerCreated(Customer customer) {

                CustomerCreatedEvent event = new CustomerCreatedEvent(
                                customer.getId(),
                                customer.getFirstName(),
                                customer.getLastName(),
                                customer.getEmail(),
                                customer.getPhone());

                sendEvent(KafkaTopics.CUSTOMER_EVENTS,
                                customer.getId(),
                                event,
                                "CUSTOMER_CREATED");
        }

        public void publishCustomerUpdated(Customer customer) {

                CustomerUpdatedEvent event = new CustomerUpdatedEvent(
                                customer.getId(),
                                customer.getFirstName(),
                                customer.getLastName(),
                                customer.getEmail(),
                                customer.getPhone(),
                                "PROFILE");

                sendEvent(KafkaTopics.CUSTOMER_EVENTS,
                                customer.getId(),
                                event,
                                "CUSTOMER_UPDATED");
        }

        public void publishCustomerDeleted(String customerId) {

                CustomerDeletedEvent event = new CustomerDeletedEvent(
                                customerId,
                                "CUSTOMER_REQUEST");

                sendEvent(KafkaTopics.CUSTOMER_EVENTS,
                                customerId,
                                event,
                                "CUSTOMER_DELETED");
        }

        private void sendEvent(String topic,
                        String key,
                        Object event,
                        String eventType) {
                try {
                        // Serialize event to JSON string FIRST
                        String payload = objectMapper
                                        .writeValueAsString(event); // ← convert to String

                        Message<String> message = MessageBuilder
                                        .withPayload(payload) // ← send String not Object
                                        .setHeader(KafkaHeaders.TOPIC, topic)
                                        .setHeader(KafkaHeaders.KEY, key)
                                        .setHeader("eventType", eventType)
                                        .build();

                        kafkaTemplate.send(message)
                                        .whenComplete((result, ex) -> {
                                                if (ex != null) {
                                                        log.error("Failed to publish "
                                                                        + "eventType={} topic={}",
                                                                        eventType, topic, ex);
                                                } else {
                                                        log.debug("Published eventType={} "
                                                                        + "topic={}", eventType, topic);
                                                }
                                        });

                } catch (JsonProcessingException e) {
                        log.error("Failed to serialize event "
                                        + "eventType={}", eventType, e);
                        throw new RuntimeException(
                                        "Event serialization failed", e);
                }
        }
}