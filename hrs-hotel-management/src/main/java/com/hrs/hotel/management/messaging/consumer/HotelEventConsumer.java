package com.hrs.hotel.management.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.event.KafkaTopics;
import com.hrs.common.event.hotel.RoomReleasedEvent;
import com.hrs.common.event.reservation.ReservationCancelledEvent;
import com.hrs.common.event.reservation.ReservationCreatedEvent;
import com.hrs.hotel.management.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class HotelEventConsumer {

        private final HotelService hotelService;
        private final ObjectMapper objectMapper;

        @KafkaListener(topics = KafkaTopics.RESERVATION_EVENTS, groupId = "hotel-management-group", containerFactory = "kafkaListenerContainerFactory")
        public void handleReservationEvent(
                        @Payload(required = false) String payload,
                        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                        @Header(value = "eventType", required = false) String eventType) {

                if (eventType == null || payload == null) {
                        log.debug("Skipping event — null eventType or payload");
                        return;
                }

                log.debug("Received event type={} from topic={}",
                                eventType, topic);

                try {
                        switch (eventType) {

                                case "RESERVATION_CREATED" -> {
                                        ReservationCreatedEvent event = objectMapper
                                                        .readValue(payload,
                                                                        ReservationCreatedEvent.class);

                                        log.info("Reservation created event received "
                                                        + "reservationId={} roomId={} "
                                                        + "checkIn={} checkOut={}",
                                                        event.getReservationId(),
                                                        event.getRoomId(),
                                                        event.getCheckInDate(),
                                                        event.getCheckOutDate());

                                        // Block room for reservation dates
                                        hotelService.blockRoom(
                                                        event.getRoomId(),
                                                        event.getHotelId(),
                                                        event.getCheckInDate(),
                                                        event.getCheckOutDate(),
                                                        event.getReservationId());
                                }

                                // case "RESERVATION_CANCELLED" -> {
                                //         ReservationCancelledEvent event = objectMapper
                                //                         .readValue(payload,
                                //                                         ReservationCancelledEvent.class);

                                //         log.info("Reservation cancelled event received "
                                //                         + "reservationId={} roomId={}",
                                //                         event.getReservationId(),
                                //                         event.getRoomId());

                                //         // Release room back to available
                                //         hotelService.releaseRoom(
                                //                         event.getRoomId(),
                                //                         event.getCheckInDate(),
                                //                         event.getCheckOutDate(),
                                //                         event.getReservationId(),
                                //                         event.getCancellationReason());
                                // }

                                default -> log.debug(
                                                "Ignoring unhandled eventType={}",
                                                eventType);
                        }

                } catch (Exception e) {
                        log.error("Failed to process reservation event "
                                        + "eventType={} payload={}",
                                        eventType, payload, e);
                }
        }

        @KafkaListener(topics = KafkaTopics.HOTEL_EVENTS, groupId = "hotel-management-group", containerFactory = "kafkaListenerContainerFactory")
        public void handleHotelEvent(
                        @Payload(required = false) String payload,
                        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                        @Header(value = "eventType", required = false) String eventType) {

                if (eventType == null || payload == null) {
                        log.debug("Skipping event — null eventType or payload");
                        return;
                }

                log.debug("Received hotel event type={} from topic={}",
                                eventType, topic);

                try {
                        if ("ROOM_RELEASED".equals(eventType)) {
                                RoomReleasedEvent event = objectMapper
                                                .readValue(payload,
                                                                RoomReleasedEvent.class);

                                log.info("Room release request received "
                                                + "roomId={} reservationId={} reason={}",
                                                event.getRoomId(),
                                                event.getReservationId(),
                                                event.getReleaseReason());

                                hotelService.releaseRoom(
                                                event.getRoomId(),
                                                event.getCheckInDate(),
                                                event.getCheckOutDate(),
                                                event.getReservationId(),
                                                event.getReleaseReason());
                        }

                } catch (Exception e) {
                        log.error("Failed to process hotel event "
                                        + "eventType={}", eventType, e);
                }
        }
}