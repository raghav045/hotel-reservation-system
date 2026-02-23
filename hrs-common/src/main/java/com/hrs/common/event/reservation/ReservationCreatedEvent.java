package com.hrs.common.event.reservation;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ReservationCreatedEvent extends BaseEvent {

    private String reservationId;
    private String customerId;
    private String hotelId;
    private String roomId;

    private String guestFirstName;
    private String guestLastName;
    private String guestEmail;
    private String guestPhone;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;
    private Integer numberOfGuests;

    private BigDecimal totalAmount;

    private String specialRequests;

    public ReservationCreatedEvent(String reservationId,
            String customerId,
            String hotelId,
            String roomId,
            String guestFirstName,
            String guestLastName,
            String guestEmail,
            String guestPhone,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            Integer numberOfNights,
            Integer numberOfGuests,
            BigDecimal totalAmount,
            String specialRequests) {
        super(EventTypes.RESERVATION_CREATED, "reservation-service");
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.guestFirstName = guestFirstName;
        this.guestLastName = guestLastName;
        this.guestEmail = guestEmail;
        this.guestPhone = guestPhone;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfNights = numberOfNights;
        this.numberOfGuests = numberOfGuests;
        this.totalAmount = totalAmount;
        this.specialRequests = specialRequests;
    }
}