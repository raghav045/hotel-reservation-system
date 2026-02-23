package com.hrs.hotel.management.dto.response;

import com.hrs.hotel.management.domain.enums.RoomStatus;
import com.hrs.hotel.management.domain.enums.RoomType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class RoomResponse {
    private String id;
    private String hotelId;
    private String roomNumber;
    private RoomType roomType;
    private Integer floor;
    private Integer capacity;
    private BigDecimal pricePerNight;
    private String currency;
    private String description;
    private RoomStatus status;
}