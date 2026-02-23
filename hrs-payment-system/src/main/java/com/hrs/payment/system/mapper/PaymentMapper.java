package com.hrs.payment.system.mapper;

import com.hrs.payment.system.domain.entity.PaymentTransaction;
import com.hrs.payment.system.domain.entity.RefundRecord;
import com.hrs.payment.system.dto.PaymentResponse;
import com.hrs.payment.system.dto.RefundResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(PaymentTransaction tx) {
        return PaymentResponse.builder()
                .id(tx.getId())
                .paymentRequestId(tx.getPaymentRequestId())
                .reservationId(tx.getReservationId())
                .customerId(tx.getCustomerId())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .status(tx.getStatus())
                .gatewayTransactionId(tx.getGatewayTransactionId())
                .cardLastFour(tx.getCardLastFour())
                .cardBrand(tx.getCardBrand())
                .failureCode(tx.getFailureCode())
                .failureMessage(tx.getFailureMessage())
                .processedAt(tx.getProcessedAt())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public RefundResponse toRefundResponse(RefundRecord refund) {
        return RefundResponse.builder()
                .id(refund.getId())
                .paymentTransactionId(
                        refund.getPaymentTransactionId())
                .reservationId(refund.getReservationId())
                .refundAmount(refund.getRefundAmount())
                .originalAmount(refund.getOriginalAmount())
                .currency(refund.getCurrency())
                .refundType(refund.getRefundType())
                .refundReason(refund.getRefundReason())
                .status(refund.getStatus())
                .estimatedRefundDays(refund.getEstimatedRefundDays())
                .processedAt(refund.getProcessedAt())
                .build();
    }
}