package com.hrs.payment.system.domain.repository;

import com.hrs.payment.system.domain.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository
        extends JpaRepository<PaymentTransaction, String> {

    // Idempotency check
    Optional<PaymentTransaction> findByPaymentRequestId(
            String paymentRequestId);

    Optional<PaymentTransaction> findByReservationId(
            String reservationId);

    List<PaymentTransaction> findAllByCustomerId(
            String customerId);
}