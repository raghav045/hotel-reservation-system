package com.hrs.reservation.system.controller;

import com.hrs.common.response.ApiResponse;
import com.hrs.common.response.PagedResponse;
import com.hrs.reservation.system.dto.CreateReservationRequest;
import com.hrs.reservation.system.dto.ReservationResponse;
import com.hrs.reservation.system.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> create(
            @Valid @RequestBody CreateReservationRequest request) {

        ReservationResponse response = reservationService.createReservation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Reservation created successfully", response));
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ApiResponse<ReservationResponse>> get(
            @PathVariable String reservationId) {

        return ResponseEntity.ok(ApiResponse.success(
                reservationService.getReservation(reservationId)));
    }

    @GetMapping("/reference/{bookingReference}")
    public ResponseEntity<ApiResponse<ReservationResponse>> getByRef(
            @PathVariable String bookingReference) {

        return ResponseEntity.ok(ApiResponse.success(
                reservationService.getByBookingReference(
                        bookingReference)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<PagedResponse<ReservationResponse>>> getCustomerReservations(
            @PathVariable String customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.success(
                reservationService.getCustomerReservations(
                        customerId, PageRequest.of(page, size))));
    }

    @PutMapping("/{reservationId}/cancel")
    public ResponseEntity<ApiResponse<ReservationResponse>> cancel(
            @PathVariable String reservationId,
            @RequestParam(defaultValue = "Customer request") String reason) {

        return ResponseEntity.ok(ApiResponse.success(
                "Reservation cancelled successfully",
                reservationService.cancelReservation(
                        reservationId, reason)));
    }
}