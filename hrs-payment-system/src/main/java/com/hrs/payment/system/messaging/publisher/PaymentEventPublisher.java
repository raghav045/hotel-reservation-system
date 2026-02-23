package com.hrs.payment.system.messaging.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.payment.PaymentCompletedEvent;
import com.hrs.common.event.payment.PaymentFailedEvent;
import com.hrs.common.event.payment.PaymentRefundedEvent;
import com.hrs.payment.system.domain.entity.PaymentTransaction;
import com.hrs.payment.system.domain.entity.RefundRecord;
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
public class PaymentEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishPaymentCompleted(
            PaymentTransaction transaction) {

        PaymentCompletedEvent event = new PaymentCompletedEvent(
                transaction.getId(),
                transaction.getPaymentRequestId(),
                transaction.getReservationId(),
                transaction.getCustomerId(),
                transaction.getAmount(),
                transaction.getGatewayTransactionId(),
                transaction.getGatewayProvider(),
                transaction.getProcessedAt(),
                transaction.getCardLastFour(),
                transaction.getCardBrand());

        sendEvent(
                KafkaTopics.PAYMENT_EVENTS,
                transaction.getReservationId(),
                event,
                "PAYMENT_COMPLETED");

        log.info("Published PaymentCompletedEvent "
                + "transactionId={} reservationId={}",
                transaction.getId(),
                transaction.getReservationId());
    }

    public void publishPaymentFailed(
            PaymentTransaction transaction) {

        PaymentFailedEvent event = new PaymentFailedEvent(
                transaction.getId(),
                transaction.getPaymentRequestId(),
                transaction.getReservationId(),
                transaction.getCustomerId(),
                transaction.getAmount(),
                transaction.getFailureCode(),
                transaction.getFailureMessage(),
                true);

        sendEvent(
                KafkaTopics.PAYMENT_EVENTS,
                transaction.getReservationId(),
                event,
                "PAYMENT_FAILED");

        log.info("Published PaymentFailedEvent "
                + "transactionId={} reservationId={}",
                transaction.getId(),
                transaction.getReservationId());
    }

    public void publishPaymentRefunded(
            RefundRecord refund,
            PaymentTransaction transaction) {

        PaymentRefundedEvent event = new PaymentRefundedEvent(
                refund.getId(),
                transaction.getId(),
                refund.getReservationId(),
                refund.getCustomerId(),
                refund.getRefundAmount(),
                refund.getOriginalAmount(),
                refund.getCurrency(),
                refund.getRefundType(),
                refund.getRefundReason(),
                refund.getGatewayRefundId(),
                refund.getProcessedAt(),
                refund.getEstimatedRefundDays());

        sendEvent(
                KafkaTopics.PAYMENT_EVENTS,
                refund.getReservationId(),
                event,
                "PAYMENT_REFUNDED");

        log.info("Published PaymentRefundedEvent "
                + "refundId={} reservationId={}",
                refund.getId(),
                refund.getReservationId());
    }

    // ── Private Helper ────────────────────────────────────────────

    private void sendEvent(String topic,
            String key,
            Object event,
            String eventType) {
        try {
            String payload = objectMapper
                    .writeValueAsString(event);

            Message<String> message = MessageBuilder
                    .withPayload(payload)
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
                                    + "topic={} partition={} "
                                    + "offset={}",
                                    eventType, topic,
                                    result.getRecordMetadata()
                                            .partition(),
                                    result.getRecordMetadata()
                                            .offset());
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