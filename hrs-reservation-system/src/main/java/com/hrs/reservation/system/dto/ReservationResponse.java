package com.hrs.reservation.system.dto;

import com.hrs.reservation.system.domain.enums.ReservationStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class ReservationResponse {
    private String id;
    private String customerId;
    private String hotelId;
    private String roomId;
    private String bookingReference;
    private ReservationStatus status;
    private String guestFirstName;
    private String guestLastName;
    private String guestEmail;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;
    private Integer numberOfGuests;
    private BigDecimal totalAmount;
    private String currency;
    private String specialRequests;
    private String paymentTransactionId;
    private Instant createdAt;
}