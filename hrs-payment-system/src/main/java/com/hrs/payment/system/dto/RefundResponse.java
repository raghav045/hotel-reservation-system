package com.hrs.payment.system.dto;

import com.hrs.payment.system.domain.enums.RefundStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class RefundResponse {
    private String id;
    private String paymentTransactionId;
    private String reservationId;
    private BigDecimal refundAmount;
    private BigDecimal originalAmount;
    private String currency;
    private String refundType;
    private String refundReason;
    private RefundStatus status;
    private Integer estimatedRefundDays;
    private Instant processedAt;
}