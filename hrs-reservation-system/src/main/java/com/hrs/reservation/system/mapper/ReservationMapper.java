package com.hrs.reservation.system.mapper;

import com.hrs.reservation.system.domain.entity.Reservation;
import com.hrs.reservation.system.dto.ReservationResponse;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponse toResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .customerId(reservation.getCustomerId())
                .hotelId(reservation.getHotelId())
                .roomId(reservation.getRoomId())
                .bookingReference(reservation.getBookingReference())
                .status(reservation.getStatus())
                .guestFirstName(reservation.getGuestFirstName())
                .guestLastName(reservation.getGuestLastName())
                .guestEmail(reservation.getGuestEmail())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .numberOfNights(reservation.getNumberOfNights())
                .numberOfGuests(reservation.getNumberOfGuests())
                .totalAmount(reservation.getTotalAmount())
                .currency(reservation.getCurrency())
                .specialRequests(reservation.getSpecialRequests())
                .paymentTransactionId(
                        reservation.getPaymentTransactionId())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}