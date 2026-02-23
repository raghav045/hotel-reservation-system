package com.hrs.common.event.reservation;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ReservationCancelledEvent extends BaseEvent {

    private String reservationId;
    private String customerId;
    private String hotelId;
    private String roomId;

    private String guestEmail;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    private BigDecimal totalAmount;

    private String cancellationReason;
    private boolean refundEligible;
    private BigDecimal refundAmount;

    public ReservationCancelledEvent(String reservationId,
            String customerId,
            String hotelId,
            String roomId,
            String guestEmail,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            BigDecimal totalAmount,
            String cancellationReason,
            boolean refundEligible,
            BigDecimal refundAmount) {
        super(EventTypes.RESERVATION_CANCELLED, "reservation-service");
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.guestEmail = guestEmail;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.cancellationReason = cancellationReason;
        this.refundEligible = refundEligible;
        this.refundAmount = refundAmount;
    }
}