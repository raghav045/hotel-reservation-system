package com.hrs.payment.system.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.payment.PaymentRequestedEvent;
import com.hrs.common.event.reservation.ReservationCancelledEvent;
import com.hrs.payment.system.dto.RefundRequest;
import com.hrs.payment.system.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    // Listen for payment requests from Reservation Service
    @KafkaListener(topics = KafkaTopics.PAYMENT_EVENTS, groupId = "payment-service-group")
    public void handlePaymentEvent(
            @Payload String payload,
            @Header(value = "eventType", required = false) String eventType) {

        if (eventType == null)
            return;

        try {
            if ("PAYMENT_REQUESTED".equals(eventType)) {
                PaymentRequestedEvent event = objectMapper
                        .readValue(payload,
                                PaymentRequestedEvent.class);

                log.info("Payment requested received "
                        + "paymentRequestId={} reservationId={}",
                        event.getPaymentRequestId(),
                        event.getReservationId());

                paymentService.processPayment(
                        event.getPaymentRequestId(),
                        event.getReservationId(),
                        event.getCustomerId(),
                        event.getAmount(),
                        event.getCurrency(),
                        event.getPaymentMethodToken());
            }
        } catch (Exception e) {
            log.error("Failed to process payment event "
                    + "type={}", eventType, e);
        }
    }

    // Listen for cancellations to trigger refunds
    @KafkaListener(topics = KafkaTopics.RESERVATION_EVENTS, groupId = "payment-service-group")
    public void handleReservationEvent(
            @Payload String payload,
            @Header(value = "eventType", required = false) String eventType) {

        if (eventType == null)
            return;

        try {
            if ("RESERVATION_CANCELLED".equals(eventType)) {
                ReservationCancelledEvent event = objectMapper
                        .readValue(payload,
                                ReservationCancelledEvent.class);

                log.info("Reservation cancelled — processing refund "
                        + "reservationId={}",
                        event.getReservationId());

                if (event.isRefundEligible()) {
                    RefundRequest refundRequest = RefundRequest
                            .builder()
                            .reservationId(event.getReservationId())
                            .refundAmount(event.getRefundAmount())
                            .refundReason(event.getCancellationReason())
                            .refundType("FULL")
                            .build();

                    paymentService.processRefund(refundRequest);
                }
            }
        } catch (Exception e) {
            log.error("Failed to process reservation event "
                    + "type={}", eventType, e);
        }
    }
}