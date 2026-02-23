package com.hrs.common.event.payment;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class PaymentRequestedEvent extends BaseEvent {

    private String paymentRequestId;
    private String reservationId;
    private String customerId;

    private BigDecimal amount;
    private String currency;

    private String paymentMethodToken;
    private String statementDescriptor;

    public PaymentRequestedEvent(String paymentRequestId,
            String reservationId,
            String customerId,
            BigDecimal amount,
            String currency,
            String paymentMethodToken,
            String statementDescriptor) {
        super(EventTypes.PAYMENT_REQUESTED, "reservation-service");
        this.paymentRequestId = paymentRequestId;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethodToken = paymentMethodToken;
        this.statementDescriptor = statementDescriptor;
    }
}