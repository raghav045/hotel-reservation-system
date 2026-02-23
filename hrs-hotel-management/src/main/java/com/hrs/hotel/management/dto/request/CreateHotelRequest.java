package com.hrs.hotel.management.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateHotelRequest {

    @NotBlank(message = "Hotel name is required")
    @Size(max = 255)
    private String name;

    private String description;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Country is required")
    private String country;

    private String postalCode;
    private String phone;

    @Email(message = "Valid email is required")
    private String email;

    @Min(1)
    @Max(5)
    private Integer starRating;
}