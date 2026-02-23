package com.hrs.reservation.system.dto;

import com.hrs.common.validation.ValidDateRange;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@ValidDateRange(checkIn = "checkInDate", checkOut = "checkOutDate", message = "Check-out must be after check-in")
public class CreateReservationRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Hotel ID is required")
    private String hotelId;

    @NotBlank(message = "Room ID is required")
    private String roomId;

    @NotNull(message = "Check-in date is required")
    @Future(message = "Check-in must be in the future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @Min(value = 1, message = "At least 1 guest required")
    @Max(value = 10, message = "Maximum 10 guests allowed")
    private Integer numberOfGuests;

    private String specialRequests;

    // Payment method token from payment gateway
    @NotBlank(message = "Payment method is required")
    private String paymentMethodToken;
}