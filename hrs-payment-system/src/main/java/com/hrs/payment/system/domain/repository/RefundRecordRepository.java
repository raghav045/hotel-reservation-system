package com.hrs.payment.system.domain.repository;

import com.hrs.payment.system.domain.entity.RefundRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRecordRepository
        extends JpaRepository<RefundRecord, String> {

    List<RefundRecord> findByReservationId(String reservationId);

    List<RefundRecord> findByPaymentTransactionId(
            String paymentTransactionId);
}