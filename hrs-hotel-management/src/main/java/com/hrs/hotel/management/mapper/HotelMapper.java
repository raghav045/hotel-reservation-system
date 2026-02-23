package com.hrs.hotel.management.mapper;

import com.hrs.hotel.management.domain.entity.Hotel;
import com.hrs.hotel.management.domain.entity.Room;
import com.hrs.hotel.management.dto.request.CreateHotelRequest;
import com.hrs.hotel.management.dto.request.CreateRoomRequest;
import com.hrs.hotel.management.dto.response.AvailabilityResponse;
import com.hrs.hotel.management.dto.response.HotelResponse;
import com.hrs.hotel.management.dto.response.RoomResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class HotelMapper {

    public Hotel toEntity(CreateHotelRequest request) {
        return Hotel.builder()
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .phone(request.getPhone())
                .email(request.getEmail())
                .starRating(request.getStarRating())
                .build();
    }

    public HotelResponse toResponse(Hotel hotel) {
        return HotelResponse.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .address(hotel.getAddress())
                .city(hotel.getCity())
                .country(hotel.getCountry())
                .postalCode(hotel.getPostalCode())
                .phone(hotel.getPhone())
                .email(hotel.getEmail())
                .starRating(hotel.getStarRating())
                .status(hotel.getStatus())
                .createdAt(hotel.getCreatedAt())
                .build();
    }

    public Room toRoomEntity(CreateRoomRequest request, Hotel hotel) {
        return Room.builder()
                .hotel(hotel)
                .roomNumber(request.getRoomNumber())
                .roomType(request.getRoomType())
                .floor(request.getFloor())
                .capacity(request.getCapacity() != null
                        ? request.getCapacity()
                        : 2)
                .pricePerNight(request.getPricePerNight())
                .currency(request.getCurrency())
                .description(request.getDescription())
                .build();
    }

    public RoomResponse toRoomResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .hotelId(room.getHotel().getId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType())
                .floor(room.getFloor())
                .capacity(room.getCapacity())
                .pricePerNight(room.getPricePerNight())
                .currency(room.getCurrency())
                .description(room.getDescription())
                .status(room.getStatus())
                .build();
    }

    public AvailabilityResponse toAvailabilityResponse(
            Room room,
            LocalDate checkIn,
            LocalDate checkOut,
            boolean available) {

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal total = room.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights));

        return AvailabilityResponse.builder()
                .roomId(room.getId())
                .hotelId(room.getHotel().getId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType().name())
                .capacity(room.getCapacity())
                .pricePerNight(room.getPricePerNight())
                .currency(room.getCurrency())
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .numberOfNights((int) nights)
                .totalAmount(total)
                .available(available)
                .build();
    }
}