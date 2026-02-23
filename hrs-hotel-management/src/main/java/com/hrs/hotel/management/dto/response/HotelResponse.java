package com.hrs.hotel.management.dto.response;

import com.hrs.hotel.management.domain.enums.HotelStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class HotelResponse {
    private String id;
    private String name;
    private String description;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    private String phone;
    private String email;
    private Integer starRating;
    private HotelStatus status;
    private Instant createdAt;
}