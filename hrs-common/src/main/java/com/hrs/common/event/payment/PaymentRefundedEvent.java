package com.hrs.common.event.payment;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor
public class PaymentRefundedEvent extends BaseEvent {

    private String refundId;
    private String originalPaymentTransactionId;
    private String reservationId;
    private String customerId;

    private BigDecimal refundAmount;
    private BigDecimal originalAmount;
    private String currency;

    private String refundType;
    private String refundReason;

    private String gatewayRefundId;
    private Instant processedAt;

    private Integer estimatedRefundDays;

    public PaymentRefundedEvent(String refundId,
            String originalPaymentTransactionId,
            String reservationId,
            String customerId,
            BigDecimal refundAmount,
            BigDecimal originalAmount,
            String currency,
            String refundType,
            String refundReason,
            String gatewayRefundId,
            Instant processedAt,
            Integer estimatedRefundDays) {
        super(EventTypes.PAYMENT_REFUNDED, "payment-service");
        this.refundId = refundId;
        this.originalPaymentTransactionId = originalPaymentTransactionId;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.refundAmount = refundAmount;
        this.originalAmount = originalAmount;
        this.currency = currency;
        this.refundType = refundType;
        this.refundReason = refundReason;
        this.gatewayRefundId = gatewayRefundId;
        this.processedAt = processedAt;
        this.estimatedRefundDays = estimatedRefundDays;
    }
}