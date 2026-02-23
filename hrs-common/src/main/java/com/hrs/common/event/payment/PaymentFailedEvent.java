package com.hrs.common.event.payment;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class PaymentFailedEvent extends BaseEvent {

    private String paymentTransactionId;
    private String paymentRequestId;
    private String reservationId;
    private String customerId;

    private BigDecimal amount;

    private String failureCode;
    private String failureMessage;
    private boolean retryable;

    public PaymentFailedEvent(String paymentTransactionId,
            String paymentRequestId,
            String reservationId,
            String customerId,
            BigDecimal amount,
            String failureCode,
            String failureMessage,
            boolean retryable) {
        super(EventTypes.PAYMENT_FAILED, "payment-service");
        this.paymentTransactionId = paymentTransactionId;
        this.paymentRequestId = paymentRequestId;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.amount = amount;
        this.failureCode = failureCode;
        this.failureMessage = failureMessage;
        this.retryable = retryable;
    }
}