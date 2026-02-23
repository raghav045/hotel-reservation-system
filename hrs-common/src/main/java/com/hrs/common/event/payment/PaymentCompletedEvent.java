package com.hrs.common.event.payment;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor
public class PaymentCompletedEvent extends BaseEvent {

    private String paymentTransactionId;
    private String paymentRequestId;
    private String reservationId;
    private String customerId;

    private BigDecimal amount;

    private String gatewayTransactionId;
    private String gatewayProvider;

    private Instant processedAt;

    private String cardLastFour;
    private String cardBrand;

    public PaymentCompletedEvent(String paymentTransactionId,
            String paymentRequestId,
            String reservationId,
            String customerId,
            BigDecimal amount,
            String gatewayTransactionId,
            String gatewayProvider,
            Instant processedAt,
            String cardLastFour,
            String cardBrand) {
        super(EventTypes.PAYMENT_COMPLETED, "payment-service");
        this.paymentTransactionId = paymentTransactionId;
        this.paymentRequestId = paymentRequestId;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.amount = amount;
        this.gatewayTransactionId = gatewayTransactionId;
        this.gatewayProvider = gatewayProvider;
        this.processedAt = processedAt;
        this.cardLastFour = cardLastFour;
        this.cardBrand = cardBrand;
    }
}