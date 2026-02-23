package com.hrs.common.event.reservation;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ReservationFailedEvent extends BaseEvent {

    private String reservationId;
    private String customerId;
    private String hotelId;
    private String roomId;

    private String guestEmail;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    private String failureReason;
    private String failureMessage;

    private String failedStep;

    public ReservationFailedEvent(String reservationId,
            String customerId,
            String hotelId,
            String roomId,
            String guestEmail,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String failureReason,
            String failureMessage,
            String failedStep) {
        super(EventTypes.RESERVATION_FAILED, "reservation-service");
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.guestEmail = guestEmail;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.failureReason = failureReason;
        this.failureMessage = failureMessage;
        this.failedStep = failedStep;
    }
}