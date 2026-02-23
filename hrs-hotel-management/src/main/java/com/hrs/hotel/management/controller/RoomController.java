package com.hrs.hotel.management.controller;

import com.hrs.common.response.ApiResponse;
import com.hrs.hotel.management.dto.request.CreateRoomRequest;
import com.hrs.hotel.management.dto.request.RoomAvailabilityRequest;
import com.hrs.hotel.management.dto.response.AvailabilityResponse;
import com.hrs.hotel.management.dto.response.RoomResponse;
import com.hrs.hotel.management.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class RoomController {

    private final HotelService hotelService;

    @PostMapping("/{hotelId}/rooms")
    public ResponseEntity<ApiResponse<RoomResponse>> addRoom(
            @PathVariable String hotelId,
            @Valid @RequestBody CreateRoomRequest request) {

        RoomResponse response = hotelService.addRoom(hotelId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Room added successfully", response));
    }

    @GetMapping("/{hotelId}/rooms")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getRooms(
            @PathVariable String hotelId) {

        return ResponseEntity.ok(ApiResponse.success(
                hotelService.getRoomsByHotel(hotelId)));
    }

    @GetMapping("/{hotelId}/rooms/available")
    public ResponseEntity<ApiResponse<List<AvailabilityResponse>>> checkAvailability(
            @PathVariable String hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {

        RoomAvailabilityRequest request = RoomAvailabilityRequest
                .builder()
                .hotelId(hotelId)
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .build();

        return ResponseEntity.ok(ApiResponse.success(
                hotelService.checkAvailability(request)));
    }

    @PostMapping("/{hotelId}/rooms/{roomId}/availability/initialize")
    public ResponseEntity<ApiResponse<Void>> initializeAvailability(
            @PathVariable String hotelId,
            @PathVariable String roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        hotelService.initializeRoomAvailability(
                roomId, hotelId, fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success(
                "Availability initialized successfully"));
    }
}