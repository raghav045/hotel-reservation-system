package com.hrs.common.event.hotel;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class RoomReservedEvent extends BaseEvent {

    private String hotelId;
    private String roomId;
    private String roomNumber;
    private String roomType;

    private String reservationId;
    private String customerId;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;

    private BigDecimal pricePerNight;
    private BigDecimal totalAmount;
    private String currency;

    public RoomReservedEvent(String hotelId,
            String roomId,
            String roomNumber,
            String roomType,
            String reservationId,
            String customerId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            Integer numberOfNights,
            BigDecimal pricePerNight,
            BigDecimal totalAmount,
            String currency) {
        super(EventTypes.ROOM_RESERVED, "hotel-management-service");
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfNights = numberOfNights;
        this.pricePerNight = pricePerNight;
        this.totalAmount = totalAmount;
        this.currency = currency;
    }
}