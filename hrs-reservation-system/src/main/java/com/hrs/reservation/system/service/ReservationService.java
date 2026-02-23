package com.hrs.reservation.system.service;

import com.hrs.common.exception.BusinessRuleException;
import com.hrs.common.exception.ResourceNotFoundException;
import com.hrs.common.response.ApiResponse;
import com.hrs.common.response.PagedResponse;
import com.hrs.reservation.system.client.dto.CustomerDto;
import com.hrs.reservation.system.client.dto.RoomAvailabilityDto;
import com.hrs.reservation.system.domain.entity.Reservation;
import com.hrs.reservation.system.domain.entity.ReservationItem;
import com.hrs.reservation.system.domain.enums.ReservationStatus;
import com.hrs.reservation.system.domain.repository.ReservationRepository;
import com.hrs.reservation.system.dto.CreateReservationRequest;
import com.hrs.reservation.system.dto.ReservationResponse;
import com.hrs.reservation.system.mapper.ReservationMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReservationService {

        private final ReservationRepository reservationRepository;
        private final ReservationSagaService sagaService;
        private final ReservationMapper reservationMapper;

        @Qualifier("hotelRestClient")
        private final RestClient hotelRestClient;

        @Qualifier("customerRestClient")
        private final RestClient customerRestClient;

        @Transactional
        public ReservationResponse createReservation(
                        CreateReservationRequest request) {

                log.info("Creating reservation customerId={} roomId={}",
                                request.getCustomerId(), request.getRoomId());

                // Step 1 — Validate customer exists
                CustomerDto customer = getCustomer(request.getCustomerId());

                // Step 2 — Validate room availability
                RoomAvailabilityDto room = checkRoomAvailability(
                                request.getHotelId(),
                                request.getRoomId(),
                                request.getCheckInDate(),
                                request.getCheckOutDate());

                if (!room.isAvailable()) {
                        throw new BusinessRuleException(
                                        "ROOM_NOT_AVAILABLE",
                                        "Room is not available for selected dates");
                }

                // Step 3 — Create reservation in DRAFT state
                long nights = ChronoUnit.DAYS.between(
                                request.getCheckInDate(),
                                request.getCheckOutDate());

                Reservation reservation = Reservation.builder()
                                .customerId(request.getCustomerId())
                                .hotelId(request.getHotelId())
                                .roomId(request.getRoomId())
                                .bookingReference(generateBookingReference())
                                .guestFirstName(customer.getFirstName())
                                .guestLastName(customer.getLastName())
                                .guestEmail(customer.getEmail())
                                .guestPhone(customer.getPhone())
                                .checkInDate(request.getCheckInDate())
                                .checkOutDate(request.getCheckOutDate())
                                .numberOfNights((int) nights)
                                .numberOfGuests(request.getNumberOfGuests() != null
                                                ? request.getNumberOfGuests()
                                                : 1)
                                .totalAmount(room.getTotalAmount())
                                .currency(room.getCurrency())
                                .specialRequests(request.getSpecialRequests())
                                .build();

                // Add reservation item
                ReservationItem item = ReservationItem.builder()
                                .reservation(reservation)
                                .roomId(room.getRoomId())
                                .roomNumber(room.getRoomNumber())
                                .roomType(room.getRoomType())
                                .pricePerNight(room.getPricePerNight())
                                .totalAmount(room.getTotalAmount())
                                .currency(room.getCurrency())
                                .build();

                reservation.getItems().add(item);
                Reservation saved = reservationRepository.save(reservation);

                // Step 4 — Start saga
                SagaData sagaData = SagaData.builder()
                                .reservationId(saved.getId())
                                .customerId(saved.getCustomerId())
                                .hotelId(saved.getHotelId())
                                .roomId(saved.getRoomId())
                                .roomNumber(room.getRoomNumber())
                                .roomType(room.getRoomType())
                                .checkInDate(saved.getCheckInDate())
                                .checkOutDate(saved.getCheckOutDate())
                                .totalAmount(saved.getTotalAmount())
                                .currency(saved.getCurrency())
                                .paymentMethodToken(request.getPaymentMethodToken())
                                .guestEmail(saved.getGuestEmail())
                                .build();

                sagaService.startSaga(saved, sagaData);

                log.info("Reservation created id={} bookingRef={}",
                                saved.getId(), saved.getBookingReference());

                return reservationMapper.toResponse(saved);
        }

        public ReservationResponse getReservation(String reservationId) {
                return reservationMapper.toResponse(
                                findReservation(reservationId));
        }

        public ReservationResponse getByBookingReference(String ref) {
                return reservationMapper.toResponse(
                                reservationRepository.findByBookingReference(ref)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Reservation", ref)));
        }

        public PagedResponse<ReservationResponse> getCustomerReservations(
                        String customerId, Pageable pageable) {

                Page<ReservationResponse> page = reservationRepository
                                .findByCustomerId(customerId, pageable)
                                .map(reservationMapper::toResponse);

                return PagedResponse.of(page);
        }

        @Transactional
        public ReservationResponse cancelReservation(
                        String reservationId, String reason) {

                sagaService.cancelReservation(reservationId, reason);

                return reservationMapper.toResponse(
                                findReservation(reservationId));
        }

        @CircuitBreaker(name = "customerServiceCB", fallbackMethod = "customerFallback")
        @Retry(name = "customerServiceRetry")
        private CustomerDto getCustomer(String customerId) {

                log.debug("Fetching customer customerId={}", customerId);

                ApiResponse<CustomerDto> response = customerRestClient
                                .get()
                                .uri("/api/v1/customers/{id}", customerId)
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });

                if (response == null || response.getData() == null) {
                        throw new ResourceNotFoundException(
                                        "Customer", customerId);
                }

                return response.getData();
        }

        @CircuitBreaker(name = "hotelServiceCB", fallbackMethod = "roomAvailabilityFallback")
        @Retry(name = "hotelServiceRetry")
        private RoomAvailabilityDto checkRoomAvailability(
                        String hotelId, String roomId,
                        LocalDate checkIn, LocalDate checkOut) {

                log.debug("Checking availability hotelId={} roomId={}",
                                hotelId, roomId);

                ApiResponse<List<RoomAvailabilityDto>> response = hotelRestClient
                                .get()
                                .uri(uriBuilder -> uriBuilder
                                                .path("/api/v1/hotels/{hotelId}/rooms/available")
                                                .queryParam("checkIn", checkIn)
                                                .queryParam("checkOut", checkOut)
                                                .build(hotelId))
                                .retrieve()
                                .body(new ParameterizedTypeReference<>() {
                                });

                if (response == null || response.getData() == null
                                || response.getData().isEmpty()) {
                        return RoomAvailabilityDto.builder()
                                        .available(false)
                                        .build();
                }

                return response.getData().stream()
                                .filter(r -> r.getRoomId().equals(roomId))
                                .findFirst()
                                .orElse(RoomAvailabilityDto.builder()
                                                .available(false)
                                                .build());
        }

        // Fallback methods
        private CustomerDto customerFallback(
                        String customerId, Exception ex) {
                log.error("Customer service unavailable customerId={}",
                                customerId, ex);
                throw new BusinessRuleException(
                                "CUSTOMER_SERVICE_UNAVAILABLE",
                                "Customer service is temporarily unavailable");
        }

        private RoomAvailabilityDto roomAvailabilityFallback(
                        String hotelId, String roomId,
                        LocalDate checkIn, LocalDate checkOut,
                        Exception ex) {
                log.error("Hotel service unavailable hotelId={}", hotelId, ex);
                throw new BusinessRuleException(
                                "HOTEL_SERVICE_UNAVAILABLE",
                                "Hotel service is temporarily unavailable");
        }

        private Reservation findReservation(String reservationId) {
                return reservationRepository.findById(reservationId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Reservation", reservationId));
        }

        private String generateBookingReference() {
                return "BK-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase();
        }
}