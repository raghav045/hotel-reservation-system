package com.hrs.reservation.system.messaging.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.hotel.RoomReleasedEvent;
import com.hrs.common.event.payment.PaymentRequestedEvent;
import com.hrs.common.event.reservation.ReservationCancelledEvent;
import com.hrs.common.event.reservation.ReservationConfirmedEvent;
import com.hrs.common.event.reservation.ReservationCreatedEvent;
import com.hrs.common.event.reservation.ReservationFailedEvent;
import com.hrs.reservation.system.domain.entity.Reservation;
import com.hrs.reservation.system.service.SagaData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventPublisher {

        private final KafkaTemplate<String, String> kafkaTemplate;
        private final ObjectMapper objectMapper;

        public void publishReservationCreated(
                        Reservation reservation,
                        SagaData sagaData) {

                ReservationCreatedEvent event = new ReservationCreatedEvent(
                                reservation.getId(),
                                reservation.getCustomerId(),
                                reservation.getHotelId(),
                                reservation.getRoomId(),
                                reservation.getGuestFirstName(),
                                reservation.getGuestLastName(),
                                reservation.getGuestEmail(),
                                reservation.getGuestPhone(),
                                reservation.getCheckInDate(),
                                reservation.getCheckOutDate(),
                                reservation.getNumberOfNights(),
                                reservation.getNumberOfGuests(),
                                reservation.getTotalAmount(),
                                reservation.getSpecialRequests());

                sendEvent(
                                KafkaTopics.RESERVATION_EVENTS,
                                reservation.getId(),
                                event,
                                "RESERVATION_CREATED");

                log.info("Published ReservationCreatedEvent "
                                + "reservationId={}",
                                reservation.getId());
        }

        public void publishReservationConfirmed(
                        Reservation reservation,
                        SagaData sagaData) {

                ReservationConfirmedEvent event = new ReservationConfirmedEvent(
                                reservation.getId(),
                                reservation.getCustomerId(),
                                reservation.getHotelId(),
                                reservation.getRoomId(),
                                sagaData.getRoomNumber(),
                                null,
                                null,
                                reservation.getGuestFirstName(),
                                reservation.getGuestLastName(),
                                reservation.getGuestEmail(),
                                reservation.getGuestPhone(),
                                reservation.getCheckInDate(),
                                reservation.getCheckOutDate(),
                                reservation.getNumberOfNights(),
                                reservation.getNumberOfGuests(),
                                reservation.getTotalAmount(),
                                reservation.getPaymentTransactionId(),
                                reservation.getBookingReference());

                sendEvent(
                                KafkaTopics.RESERVATION_EVENTS,
                                reservation.getId(),
                                event,
                                "RESERVATION_CONFIRMED");

                log.info("Published ReservationConfirmedEvent "
                                + "reservationId={} bookingRef={}",
                                reservation.getId(),
                                reservation.getBookingReference());
        }

        public void publishReservationCancelled(
                        Reservation reservation,
                        String reason) {

                ReservationCancelledEvent event = new ReservationCancelledEvent(
                                reservation.getId(),
                                reservation.getCustomerId(),
                                reservation.getHotelId(),
                                reservation.getRoomId(),
                                reservation.getGuestEmail(),
                                reservation.getCheckInDate(),
                                reservation.getCheckOutDate(),
                                reservation.getTotalAmount(),
                                reason,
                                true,
                                reservation.getTotalAmount());

                sendEvent(
                                KafkaTopics.RESERVATION_EVENTS,
                                reservation.getId(),
                                event,
                                "RESERVATION_CANCELLED");

                log.info("Published ReservationCancelledEvent "
                                + "reservationId={}",
                                reservation.getId());
        }

        public void publishReservationFailed(
                        Reservation reservation,
                        String reason,
                        String failedStep) {

                ReservationFailedEvent event = new ReservationFailedEvent(
                                reservation.getId(),
                                reservation.getCustomerId(),
                                reservation.getHotelId(),
                                reservation.getRoomId(),
                                reservation.getGuestEmail(),
                                reservation.getCheckInDate(),
                                reservation.getCheckOutDate(),
                                "PAYMENT_FAILED",
                                reason,
                                failedStep);

                sendEvent(
                                KafkaTopics.RESERVATION_EVENTS,
                                reservation.getId(),
                                event,
                                "RESERVATION_FAILED");

                log.info("Published ReservationFailedEvent "
                                + "reservationId={}",
                                reservation.getId());
        }

        public void publishRoomReleaseRequest(
                        String reservationId,
                        String roomId,
                        LocalDate checkIn,
                        LocalDate checkOut,
                        String reason) {

                RoomReleasedEvent event = new RoomReleasedEvent(
                                null,
                                roomId,
                                null,
                                reservationId,
                                checkIn,
                                checkOut,
                                reason);

                sendEvent(
                                KafkaTopics.HOTEL_EVENTS,
                                reservationId,
                                event,
                                "ROOM_RELEASED");

                log.info("Published RoomReleaseRequest "
                                + "reservationId={} roomId={}",
                                reservationId, roomId);
        }

        public void publishPaymentRequest(
                        SagaData sagaData,
                        String paymentRequestId) {

                PaymentRequestedEvent event = new PaymentRequestedEvent(
                                paymentRequestId,
                                sagaData.getReservationId(),
                                sagaData.getCustomerId(),
                                sagaData.getTotalAmount(),
                                sagaData.getCurrency(),
                                sagaData.getPaymentMethodToken(),
                                "Hotel booking - "
                                                + sagaData.getReservationId());

                sendEvent(
                                KafkaTopics.PAYMENT_EVENTS,
                                sagaData.getReservationId(),
                                event,
                                "PAYMENT_REQUESTED");

                log.info("Published PaymentRequestedEvent "
                                + "paymentRequestId={} reservationId={}",
                                paymentRequestId,
                                sagaData.getReservationId());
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