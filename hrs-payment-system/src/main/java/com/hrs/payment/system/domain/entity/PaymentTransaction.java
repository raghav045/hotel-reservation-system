package com.hrs.payment.system.domain.entity;

import com.hrs.payment.system.domain.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    // Idempotency key — prevents double charging
    @Column(nullable = false, unique = true)
    private String paymentRequestId;

    @Column(nullable = false)
    private String reservationId;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    // Gateway fields — mocked for MVP
    private String gatewayTransactionId;
    private String gatewayProvider;
    private String cardLastFour;
    private String cardBrand;

    private String failureCode;
    private String failureMessage;

    private Instant processedAt;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}