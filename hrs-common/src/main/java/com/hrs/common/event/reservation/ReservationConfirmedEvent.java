package com.hrs.common.event.reservation;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ReservationConfirmedEvent extends BaseEvent {

    private String reservationId;
    private String customerId;
    private String hotelId;
    private String roomId;
    private String roomNumber;
    private String hotelName;
    private String hotelAddress;

    private String guestFirstName;
    private String guestLastName;
    private String guestEmail;
    private String guestPhone;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;
    private Integer numberOfGuests;

    private BigDecimal totalAmount;

    private String paymentTransactionId;
    private String bookingReference;

    public ReservationConfirmedEvent(String reservationId,
            String customerId,
            String hotelId,
            String roomId,
            String roomNumber,
            String hotelName,
            String hotelAddress,
            String guestFirstName,
            String guestLastName,
            String guestEmail,
            String guestPhone,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            Integer numberOfNights,
            Integer numberOfGuests,
            BigDecimal totalAmount,
            String paymentTransactionId,
            String bookingReference) {
        super(EventTypes.RESERVATION_CONFIRMED, "reservation-service");
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.hotelName = hotelName;
        this.hotelAddress = hotelAddress;
        this.guestFirstName = guestFirstName;
        this.guestLastName = guestLastName;
        this.guestEmail = guestEmail;
        this.guestPhone = guestPhone;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfNights = numberOfNights;
        this.numberOfGuests = numberOfGuests;
        this.totalAmount = totalAmount;
        this.paymentTransactionId = paymentTransactionId;
        this.bookingReference = bookingReference;
    }
}