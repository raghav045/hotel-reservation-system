package com.hrs.payment.system.dto;

import com.hrs.payment.system.domain.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class PaymentResponse {
    private String id;
    private String paymentRequestId;
    private String reservationId;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String gatewayTransactionId;
    private String cardLastFour;
    private String cardBrand;
    private String failureCode;
    private String failureMessage;
    private Instant processedAt;
    private Instant createdAt;
}