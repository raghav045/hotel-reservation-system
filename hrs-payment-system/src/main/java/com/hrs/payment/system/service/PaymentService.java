package com.hrs.payment.system.service;

import com.hrs.common.exception.BusinessRuleException;
import com.hrs.common.exception.ResourceNotFoundException;
import com.hrs.payment.system.domain.entity.PaymentTransaction;
import com.hrs.payment.system.domain.entity.RefundRecord;
import com.hrs.payment.system.domain.enums.PaymentStatus;
import com.hrs.payment.system.domain.enums.RefundStatus;
import com.hrs.payment.system.domain.repository.PaymentTransactionRepository;
import com.hrs.payment.system.domain.repository.RefundRecordRepository;
import com.hrs.payment.system.dto.RefundRequest;
import com.hrs.payment.system.dto.PaymentResponse;
import com.hrs.payment.system.dto.RefundResponse;
import com.hrs.payment.system.mapper.PaymentMapper;
import com.hrs.payment.system.messaging.publisher.PaymentEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentTransactionRepository transactionRepository;
    private final RefundRecordRepository refundRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentEventPublisher eventPublisher;

    @Transactional
    public void processPayment(String paymentRequestId,
            String reservationId,
            String customerId,
            BigDecimal amount,
            String currency,
            String paymentMethodToken) {

        log.info("Processing payment paymentRequestId={} "
                + "reservationId={} amount={}",
                paymentRequestId, reservationId, amount);

        // Idempotency check — if already processed, skip
        transactionRepository
                .findByPaymentRequestId(paymentRequestId)
                .ifPresent(existing -> {
                    log.warn("Duplicate payment request detected "
                            + "paymentRequestId={}", paymentRequestId);
                    // Re-publish result based on existing status
                    republishExistingResult(existing);
                    return;
                });

        // Create transaction record
        PaymentTransaction transaction = PaymentTransaction.builder()
                .paymentRequestId(paymentRequestId)
                .reservationId(reservationId)
                .customerId(customerId)
                .amount(amount)
                .currency(currency)
                .status(PaymentStatus.PENDING)
                .build();

        transactionRepository.save(transaction);

        // Mock payment gateway call
        // In production replace with Stripe/Braintree SDK call
        MockPaymentResult result = mockGatewayCall(
                paymentMethodToken, amount);

        if (result.isSuccess()) {
            transaction.setStatus(PaymentStatus.COMPLETED);
            transaction.setGatewayTransactionId(
                    result.getGatewayTransactionId());
            transaction.setGatewayProvider("MOCK_GATEWAY");
            transaction.setCardLastFour(result.getCardLastFour());
            transaction.setCardBrand(result.getCardBrand());
            transaction.setProcessedAt(Instant.now());
            transactionRepository.save(transaction);

            log.info("Payment completed transactionId={}",
                    transaction.getId());

            eventPublisher.publishPaymentCompleted(transaction);

        } else {
            transaction.setStatus(PaymentStatus.FAILED);
            transaction.setFailureCode(result.getFailureCode());
            transaction.setFailureMessage(result.getFailureMessage());
            transaction.setProcessedAt(Instant.now());
            transactionRepository.save(transaction);

            log.warn("Payment failed transactionId={} reason={}",
                    transaction.getId(), result.getFailureMessage());

            eventPublisher.publishPaymentFailed(transaction);
        }
    }

    @Transactional
    public RefundResponse processRefund(RefundRequest request) {

        log.info("Processing refund reservationId={}",
                request.getReservationId());

        PaymentTransaction transaction = transactionRepository
                .findByReservationId(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "PaymentTransaction",
                        request.getReservationId()));

        if (transaction.getStatus() != PaymentStatus.COMPLETED) {
            throw new BusinessRuleException(
                    "PAYMENT_NOT_COMPLETED",
                    "Only completed payments can be refunded");
        }

        RefundRecord refund = RefundRecord.builder()
                .paymentTransactionId(transaction.getId())
                .reservationId(request.getReservationId())
                .customerId(transaction.getCustomerId())
                .refundAmount(request.getRefundAmount())
                .originalAmount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .refundType(request.getRefundType())
                .refundReason(request.getRefundReason())
                .status(RefundStatus.PENDING)
                .build();

        refundRepository.save(refund);

        // Mock refund gateway call
        refund.setStatus(RefundStatus.COMPLETED);
        refund.setGatewayRefundId(
                "REF-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());
        refund.setProcessedAt(Instant.now());
        refundRepository.save(refund);

        // Update transaction status
        transaction.setStatus(PaymentStatus.REFUNDED);
        transactionRepository.save(transaction);

        log.info("Refund processed refundId={}", refund.getId());

        eventPublisher.publishPaymentRefunded(
                refund, transaction);

        return paymentMapper.toRefundResponse(refund);
    }

    public PaymentResponse getPayment(String transactionId) {
        return paymentMapper.toResponse(
                transactionRepository.findById(transactionId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Payment", transactionId)));
    }

    public PaymentResponse getPaymentByReservation(
            String reservationId) {
        return paymentMapper.toResponse(
                transactionRepository
                        .findByReservationId(reservationId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Payment", reservationId)));
    }

    public List<PaymentResponse> getCustomerPayments(
            String customerId) {
        return transactionRepository
                .findAllByCustomerId(customerId)
                .stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RefundResponse> getRefundsByReservation(
            String reservationId) {
        return refundRepository
                .findByReservationId(reservationId)
                .stream()
                .map(paymentMapper::toRefundResponse)
                .collect(Collectors.toList());
    }

    private MockPaymentResult mockGatewayCall(
            String token, BigDecimal amount) {

        // Simulate gateway response
        // Token ending in "fail" simulates failure for testing
        if (token != null && token.endsWith("fail")) {
            return MockPaymentResult.builder()
                    .success(false)
                    .failureCode("CARD_DECLINED")
                    .failureMessage("Card was declined")
                    .build();
        }

        return MockPaymentResult.builder()
                .success(true)
                .gatewayTransactionId(
                        "TXN-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase())
                .cardLastFour("4242")
                .cardBrand("VISA")
                .build();
    }

    private void republishExistingResult(
            PaymentTransaction existing) {
        if (existing.getStatus() == PaymentStatus.COMPLETED) {
            eventPublisher.publishPaymentCompleted(existing);
        } else if (existing.getStatus() == PaymentStatus.FAILED) {
            eventPublisher.publishPaymentFailed(existing);
        }
    }

    @lombok.Builder
    @lombok.Getter
    static class MockPaymentResult {
        private boolean success;
        private String gatewayTransactionId;
        private String cardLastFour;
        private String cardBrand;
        private String failureCode;
        private String failureMessage;
    }
}