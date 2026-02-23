package com.hrs.common.event.hotel;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Getter

@NoArgsConstructor
public class RoomReleasedEvent extends BaseEvent {

    private String hotelId;
    private String roomId;
    private String roomNumber;

    private String reservationId;

    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String releaseReason;

    public RoomReleasedEvent(String hotelId,
            String roomId,
            String roomNumber,
            String reservationId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String releaseReason) {
        super(EventTypes.ROOM_RELEASED, "hotel-management-service");
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.reservationId = reservationId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.releaseReason = releaseReason;
    }
}