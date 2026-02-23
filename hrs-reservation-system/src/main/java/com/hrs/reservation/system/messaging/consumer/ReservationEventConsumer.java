package com.hrs.reservation.system.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.hotel.RoomReservedEvent;
import com.hrs.common.event.payment.PaymentCompletedEvent;
import com.hrs.common.event.payment.PaymentFailedEvent;
import com.hrs.reservation.system.service.ReservationSagaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventConsumer {

    private final ReservationSagaService sagaService;
    private final ObjectMapper objectMapper;

    // Listen for room reserved from Hotel Management
    @KafkaListener(topics = KafkaTopics.HOTEL_EVENTS, groupId = "reservation-service-group")
    public void handleHotelEvent(
            @Payload String payload,
            @Header(value = "eventType", required = false) String eventType) {

        if (eventType == null)
            return;

        try {
            if ("ROOM_RESERVED".equals(eventType)) {
                RoomReservedEvent event = objectMapper
                        .readValue(payload, RoomReservedEvent.class);

                log.info("Room reserved event received "
                        + "reservationId={}",
                        event.getReservationId());

                sagaService.onRoomReserved(
                        event.getReservationId(),
                        event.getRoomNumber(),
                        event.getRoomType());
            }
        } catch (Exception e) {
            log.error("Failed to process hotel event "
                    + "type={}", eventType, e);
        }
    }

    // Listen for payment events from Payment Service
    @KafkaListener(topics = KafkaTopics.PAYMENT_EVENTS, groupId = "reservation-service-group")
    public void handlePaymentEvent(
            @Payload String payload,
            @Header(value = "eventType", required = false) String eventType) {

        if (eventType == null)
            return;

        try {
            if ("PAYMENT_COMPLETED".equals(eventType)) {
                PaymentCompletedEvent event = objectMapper
                        .readValue(payload,
                                PaymentCompletedEvent.class);

                log.info("Payment completed event received "
                        + "reservationId={}",
                        event.getReservationId());

                sagaService.onPaymentCompleted(
                        event.getReservationId(),
                        event.getPaymentTransactionId());

            } else if ("PAYMENT_FAILED".equals(eventType)) {
                PaymentFailedEvent event = objectMapper
                        .readValue(payload, PaymentFailedEvent.class);

                log.info("Payment failed event received "
                        + "reservationId={}",
                        event.getReservationId());

                sagaService.onPaymentFailed(
                        event.getReservationId(),
                        event.getFailureMessage());
            }
        } catch (Exception e) {
            log.error("Failed to process payment event "
                    + "type={}", eventType, e);
        }
    }
}