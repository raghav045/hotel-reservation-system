package com.hrs.hotel.management.dto.request;

import com.hrs.common.validation.ValidDateRange;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@ValidDateRange(checkIn = "checkInDate", checkOut = "checkOutDate", message = "Check-out date must be after check-in date")
public class RoomAvailabilityRequest {

    @NotBlank(message = "Hotel ID is required")
    private String hotelId;

    @NotNull(message = "Check-in date is required")
    @Future(message = "Check-in date must be in the future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    private String roomType;
}