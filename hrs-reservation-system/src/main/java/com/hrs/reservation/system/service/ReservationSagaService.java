package com.hrs.reservation.system.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrs.common.exception.BusinessRuleException;
import com.hrs.common.exception.ResourceNotFoundException;
import com.hrs.reservation.system.domain.entity.Reservation;
import com.hrs.reservation.system.domain.entity.ReservationSaga;
import com.hrs.reservation.system.domain.enums.ReservationStatus;
import com.hrs.reservation.system.domain.enums.SagaStatus;
import com.hrs.reservation.system.domain.repository.ReservationRepository;
import com.hrs.reservation.system.domain.repository.ReservationSagaRepository;
import com.hrs.reservation.system.messaging.publisher.ReservationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationSagaService {

        private final ReservationSagaRepository sagaRepository;
        private final ReservationRepository reservationRepository;
        private final ReservationEventPublisher eventPublisher;
        private final ObjectMapper objectMapper;

        @Transactional
        public void startSaga(Reservation reservation,
                        SagaData sagaData) {

                log.info("Starting saga reservationId={}",
                                reservation.getId());

                ReservationSaga saga = ReservationSaga.builder()
                                .reservationId(reservation.getId())
                                .currentStep("ROOM_RESERVATION")
                                .status(SagaStatus.STARTED)
                                .sagaData(toJson(sagaData))
                                .build();

                sagaRepository.save(saga);
                sagaRepository.flush();

                eventPublisher.publishReservationCreated(
                                reservation, sagaData);

                log.info("Saga started — waiting for room reservation "
                                + "reservationId={}", reservation.getId());
        }

        @Transactional
        public void onRoomReserved(String reservationId,
                        String roomNumber,
                        String roomType) {

                log.info("=== SAGA STEP 2 === reservationId={}",
                                reservationId);

                ReservationSaga saga = sagaRepository
                                .findByReservationId(reservationId)
                                .orElse(null);

                if (saga == null) {
                        log.warn("Saga not found reservationId={} "
                                        + "— skipping stale event", reservationId);
                        return;
                }

                if (saga.getStatus() == SagaStatus.COMPLETED
                                || saga.getStatus() == SagaStatus.FAILED) {
                        log.warn("Saga already in terminal state={} "
                                        + "reservationId={} — skipping",
                                        saga.getStatus(), reservationId);
                        return;
                }

                SagaData sagaData = fromJson(saga.getSagaData());

                saga.setCurrentStep("PAYMENT_PROCESSING");
                saga.setStatus(SagaStatus.ROOM_RESERVED);
                sagaData.setRoomNumber(roomNumber);
                sagaData.setRoomType(roomType);

                String paymentRequestId = UUID.randomUUID().toString();
                sagaData.setPaymentRequestId(paymentRequestId);
                saga.setSagaData(toJson(sagaData));
                sagaRepository.save(saga);

                updateReservationStatus(reservationId,
                                ReservationStatus.PENDING_PAYMENT);

                log.info("Publishing payment request "
                                + "paymentRequestId={} reservationId={}",
                                paymentRequestId, reservationId);

                eventPublisher.publishPaymentRequest(
                                sagaData, paymentRequestId);

                log.info("=== SAGA STEP 2 COMPLETE === "
                                + "paymentRequestId={}", paymentRequestId);
        }

        @Transactional
        public void onPaymentCompleted(String reservationId,
                        String paymentTransactionId) {

                log.info("=== SAGA STEP 3a === Payment completed "
                                + "reservationId={}", reservationId);

                ReservationSaga saga = sagaRepository
                                .findByReservationId(reservationId)
                                .orElse(null);

                if (saga == null) {
                        log.warn("Saga not found reservationId={} "
                                        + "— skipping", reservationId);
                        return;
                }

                if (saga.getStatus() == SagaStatus.COMPLETED
                                || saga.getStatus() == SagaStatus.FAILED) {
                        log.warn("Saga already in terminal state={} "
                                        + "— skipping duplicate payment event",
                                        saga.getStatus());
                        return;
                }

                SagaData sagaData = fromJson(saga.getSagaData());

                saga.setCurrentStep("COMPLETED");
                saga.setStatus(SagaStatus.COMPLETED);
                sagaRepository.save(saga);

                Reservation reservation = findReservation(reservationId);
                reservation.setStatus(ReservationStatus.CONFIRMED);
                reservation.setPaymentTransactionId(paymentTransactionId);
                reservationRepository.save(reservation);

                eventPublisher.publishReservationConfirmed(
                                reservation, sagaData);

                log.info("=== SAGA COMPLETE === Reservation confirmed "
                                + "bookingRef={}",
                                reservation.getBookingReference());
        }

        @Transactional
        public void onPaymentFailed(String reservationId,
                        String reason) {

                log.info("=== SAGA STEP 3b === Payment failed "
                                + "reservationId={} reason={}",
                                reservationId, reason);

                ReservationSaga saga = sagaRepository
                                .findByReservationId(reservationId)
                                .orElse(null);

                if (saga == null) {
                        log.warn("Saga not found reservationId={} "
                                        + "— skipping", reservationId);
                        return;
                }

                if (saga.getStatus() == SagaStatus.COMPLETED
                                || saga.getStatus() == SagaStatus.FAILED) {
                        log.warn("Saga already in terminal state={} "
                                        + "— skipping duplicate failure event",
                                        saga.getStatus());
                        return;
                }

                SagaData sagaData = fromJson(saga.getSagaData());

                saga.setCurrentStep("COMPENSATING");
                saga.setStatus(SagaStatus.COMPENSATING);
                saga.setFailureReason(reason);
                sagaRepository.save(saga);

                eventPublisher.publishRoomReleaseRequest(
                                reservationId,
                                sagaData.getRoomId(),
                                sagaData.getCheckInDate(),
                                sagaData.getCheckOutDate(),
                                "PAYMENT_FAILED");

                Reservation reservation = findReservation(reservationId);
                reservation.setStatus(ReservationStatus.FAILED);
                reservation.setCancellationReason(reason);
                reservationRepository.save(reservation);
                saga.setCurrentStep("FAILED");
                saga.setStatus(SagaStatus.FAILED);
                sagaRepository.save(saga);

                eventPublisher.publishReservationFailed(
                                reservation, reason, "PAYMENT_PROCESSING");

                log.info("=== SAGA COMPENSATION COMPLETE === "
                                + "reservationId={}", reservationId);
        }

        @Transactional
        public void cancelReservation(String reservationId,
                        String reason) {

                log.info("Cancelling reservation id={}", reservationId);

                Reservation reservation = findReservation(reservationId);

                if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
                        throw new BusinessRuleException(
                                        "INVALID_STATUS",
                                        "Only confirmed reservations can be cancelled");
                }

                eventPublisher.publishRoomReleaseRequest(
                                reservationId,
                                reservation.getRoomId(),
                                reservation.getCheckInDate(),
                                reservation.getCheckOutDate(),
                                "RESERVATION_CANCELLED");

                reservation.setStatus(ReservationStatus.CANCELLED);
                reservation.setCancellationReason(reason);
                reservationRepository.save(reservation);

                eventPublisher.publishReservationCancelled(
                                reservation, reason);

                log.info("Reservation cancelled id={}", reservationId);
        }

        private void updateReservationStatus(String reservationId,
                        ReservationStatus status) {
                Reservation reservation = findReservation(reservationId);
                reservation.setStatus(status);
                reservationRepository.save(reservation);
        }

        private Reservation findReservation(String reservationId) {
                return reservationRepository
                                .findById(reservationId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Reservation", reservationId));
        }

        private String toJson(Object obj) {
                try {
                        return objectMapper.writeValueAsString(obj);
                } catch (JsonProcessingException e) {
                        throw new RuntimeException(
                                        "Failed to serialize saga data", e);
                }
        }

        private SagaData fromJson(String json) {
                try {
                        return objectMapper.readValue(json, SagaData.class);
                } catch (JsonProcessingException e) {
                        throw new RuntimeException(
                                        "Failed to deserialize saga data", e);
                }
        }
}