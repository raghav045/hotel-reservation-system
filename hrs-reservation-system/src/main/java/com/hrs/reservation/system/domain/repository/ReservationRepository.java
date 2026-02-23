package com.hrs.reservation.system.domain.repository;

import com.hrs.reservation.system.domain.entity.Reservation;
import com.hrs.reservation.system.domain.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, String> {

    Page<Reservation> findByCustomerId(
            String customerId, Pageable pageable);

    Optional<Reservation> findByBookingReference(
            String bookingReference);

    Optional<Reservation> findByIdAndCustomerId(
            String id, String customerId);

    boolean existsByRoomIdAndStatusIn(
            String roomId,
            java.util.List<ReservationStatus> statuses);
}