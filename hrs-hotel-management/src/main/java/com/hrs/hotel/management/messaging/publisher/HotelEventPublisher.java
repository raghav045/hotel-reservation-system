package com.hrs.hotel.management.messaging.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.hotel.RoomReleasedEvent;
import com.hrs.common.event.hotel.RoomReservedEvent;
import com.hrs.hotel.management.domain.entity.Room;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class HotelEventPublisher {

        private final KafkaTemplate<String, String> kafkaTemplate;
        private final ObjectMapper objectMapper;

        public void publishRoomReserved(Room room,
                        String hotelId,
                        String reservationId,
                        LocalDate checkIn,
                        LocalDate checkOut) {

                long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
                BigDecimal total = room.getPricePerNight()
                                .multiply(BigDecimal.valueOf(nights));

                RoomReservedEvent event = new RoomReservedEvent(
                                hotelId,
                                room.getId(),
                                room.getRoomNumber(),
                                room.getRoomType().name(),
                                reservationId,
                                null,
                                checkIn,
                                checkOut,
                                (int) nights,
                                room.getPricePerNight(),
                                total,
                                room.getCurrency());

                sendEvent(
                                KafkaTopics.HOTEL_EVENTS,
                                reservationId,
                                event,
                                "ROOM_RESERVED");

                log.info("Published RoomReservedEvent roomId={} "
                                + "reservationId={}",
                                room.getId(), reservationId);
        }

        public void publishRoomReleased(Room room,
                        String reservationId,
                        LocalDate checkIn,
                        LocalDate checkOut,
                        String reason) {

                RoomReleasedEvent event = new RoomReleasedEvent(
                                room.getHotel().getId(),
                                room.getId(),
                                room.getRoomNumber(),
                                reservationId,
                                checkIn,
                                checkOut,
                                reason);

                sendEvent(
                                KafkaTopics.HOTEL_EVENTS,
                                reservationId,
                                event,
                                "ROOM_RELEASED");

                log.info("Published RoomReleasedEvent roomId={} "
                                + "reservationId={}",
                                room.getId(), reservationId);
        }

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
                                                                        + "topic={}",
                                                                        eventType, topic);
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