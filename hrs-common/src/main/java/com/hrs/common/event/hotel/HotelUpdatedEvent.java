package com.hrs.common.event.hotel;

import com.hrs.common.event.BaseEvent;
import com.hrs.common.event.EventTypes;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class HotelUpdatedEvent extends BaseEvent {

    private String hotelId;
    private String hotelName;
    private String city;
    private String country;

    private String updateType;
    private boolean reservationsEnabled;

    public HotelUpdatedEvent(String hotelId,
            String hotelName,
            String city,
            String country,
            String updateType,
            boolean reservationsEnabled) {
        super(EventTypes.HOTEL_UPDATED, "hotel-management-service");
        this.hotelId = hotelId;
        this.hotelName = hotelName;
        this.city = city;
        this.country = country;
        this.updateType = updateType;
        this.reservationsEnabled = reservationsEnabled;
    }
}