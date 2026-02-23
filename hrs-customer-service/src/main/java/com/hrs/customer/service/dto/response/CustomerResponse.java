package com.hrs.customer.service.dto.response;

import com.hrs.customer.service.domain.enums.CustomerStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class CustomerResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private String country;
    private CustomerStatus status;
    private Instant createdAt;
}