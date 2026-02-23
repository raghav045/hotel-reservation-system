package com.hrs.hotel.management.controller;

import com.hrs.common.response.ApiResponse;
import com.hrs.common.response.PagedResponse;
import com.hrs.hotel.management.dto.request.CreateHotelRequest;
import com.hrs.hotel.management.dto.response.HotelResponse;
import com.hrs.hotel.management.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<ApiResponse<HotelResponse>> createHotel(
            @Valid @RequestBody CreateHotelRequest request) {

        HotelResponse response = hotelService.createHotel(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Hotel created successfully", response));
    }

    @GetMapping("/{hotelId}")
    public ResponseEntity<ApiResponse<HotelResponse>> getHotel(
            @PathVariable String hotelId) {

        return ResponseEntity.ok(ApiResponse.success(
                hotelService.getHotel(hotelId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<HotelResponse>>> getAllHotels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {

        PagedResponse<HotelResponse> response = hotelService
                .getAllHotels(PageRequest.of(page, size,
                        Sort.by(sortBy).ascending()));

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<PagedResponse<HotelResponse>>> getHotelsByCity(
            @PathVariable String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<HotelResponse> response = hotelService
                .getHotelsByCity(city,
                        PageRequest.of(page, size));

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}