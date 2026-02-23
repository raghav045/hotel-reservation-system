package com.hrs.reservation.system.domain.repository;

import com.hrs.reservation.system.domain.entity.ReservationSaga;
import com.hrs.reservation.system.domain.enums.SagaStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationSagaRepository
        extends JpaRepository<ReservationSaga, String> {

    Optional<ReservationSaga> findByReservationId(
            String reservationId);

    // Used on startup to resume incomplete sagas
    List<ReservationSaga> findByStatusIn(
            List<SagaStatus> statuses);
}