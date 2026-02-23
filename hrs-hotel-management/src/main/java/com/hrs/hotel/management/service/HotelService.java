package com.hrs.hotel.management.service;

import com.hrs.common.exception.BusinessRuleException;
import com.hrs.common.exception.ResourceNotFoundException;
import com.hrs.common.response.PagedResponse;
import com.hrs.hotel.management.domain.entity.Hotel;
import com.hrs.hotel.management.domain.entity.Room;
import com.hrs.hotel.management.domain.entity.RoomAvailability;
import com.hrs.hotel.management.domain.enums.HotelStatus;
import com.hrs.hotel.management.domain.enums.RoomStatus;
import com.hrs.hotel.management.domain.repository.HotelRepository;
import com.hrs.hotel.management.domain.repository.RoomAvailabilityRepository;
import com.hrs.hotel.management.domain.repository.RoomRepository;
import com.hrs.hotel.management.dto.request.CreateHotelRequest;
import com.hrs.hotel.management.dto.request.CreateRoomRequest;
import com.hrs.hotel.management.dto.request.RoomAvailabilityRequest;
import com.hrs.hotel.management.dto.response.AvailabilityResponse;
import com.hrs.hotel.management.dto.response.HotelResponse;
import com.hrs.hotel.management.dto.response.RoomResponse;
import com.hrs.hotel.management.mapper.HotelMapper;
import com.hrs.hotel.management.messaging.publisher.HotelEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class HotelService {

        private final HotelRepository hotelRepository;
        private final RoomRepository roomRepository;
        private final RoomAvailabilityRepository availabilityRepository;
        private final HotelMapper hotelMapper;
        private final HotelEventPublisher eventPublisher;

        @Transactional
        public HotelResponse createHotel(CreateHotelRequest request) {
                log.info("Creating hotel name={}", request.getName());

                Hotel hotel = hotelMapper.toEntity(request);
                Hotel saved = hotelRepository.save(hotel);

                log.info("Hotel created id={}", saved.getId());
                return hotelMapper.toResponse(saved);
        }

        public HotelResponse getHotel(String hotelId) {
                Hotel hotel = findActiveHotel(hotelId);
                return hotelMapper.toResponse(hotel);
        }

        public PagedResponse<HotelResponse> getAllHotels(Pageable pageable) {
                Page<HotelResponse> page = hotelRepository
                                .findByStatus(HotelStatus.ACTIVE, pageable)
                                .map(hotelMapper::toResponse);
                return PagedResponse.of(page);
        }

        public PagedResponse<HotelResponse> getHotelsByCity(
                        String city, Pageable pageable) {
                Page<HotelResponse> page = hotelRepository
                                .findByCityAndStatus(city, HotelStatus.ACTIVE, pageable)
                                .map(hotelMapper::toResponse);
                return PagedResponse.of(page);
        }

        @Transactional
        public RoomResponse addRoom(String hotelId,
                        CreateRoomRequest request) {
                log.info("Adding room to hotel hotelId={} roomNumber={}",
                                hotelId, request.getRoomNumber());

                Hotel hotel = findActiveHotel(hotelId);

                if (roomRepository.existsByHotelIdAndRoomNumber(
                                hotelId, request.getRoomNumber())) {
                        throw new BusinessRuleException(
                                        "ROOM_NUMBER_EXISTS",
                                        "Room number " + request.getRoomNumber()
                                                        + " already exists in this hotel");
                }

                Room room = hotelMapper.toRoomEntity(request, hotel);
                Room saved = roomRepository.save(room);

                log.info("Room added id={}", saved.getId());
                return hotelMapper.toRoomResponse(saved);
        }

        public List<RoomResponse> getRoomsByHotel(String hotelId) {
                findActiveHotel(hotelId);
                return roomRepository.findByHotelId(hotelId)
                                .stream()
                                .map(hotelMapper::toRoomResponse)
                                .collect(Collectors.toList());
        }

        @Transactional
        public void initializeRoomAvailability(String roomId,
                        String hotelId,
                        LocalDate fromDate,
                        LocalDate toDate) {
                log.info("Initializing availability roomId={} from={} to={}",
                                roomId, fromDate, toDate);

                List<RoomAvailability> slots = new ArrayList<>();
                LocalDate current = fromDate;

                while (current.isBefore(toDate)) {
                        if (!availabilityRepository.existsByRoomIdAndDate(
                                        roomId, current)) {
                                slots.add(RoomAvailability.builder()
                                                .roomId(roomId)
                                                .hotelId(hotelId)
                                                .date(current)
                                                .status(RoomStatus.AVAILABLE)
                                                .build());
                        }
                        current = current.plusDays(1);
                }

                availabilityRepository.saveAll(slots);
                log.info("Initialized {} availability slots", slots.size());
        }

        public List<AvailabilityResponse> checkAvailability(
                        RoomAvailabilityRequest request) {

                log.info("Checking availability hotelId={} checkIn={} checkOut={}",
                                request.getHotelId(),
                                request.getCheckInDate(),
                                request.getCheckOutDate());

                long nights = ChronoUnit.DAYS.between(
                                request.getCheckInDate(), request.getCheckOutDate());

                List<String> availableRoomIds = availabilityRepository
                                .findAvailableRoomIds(
                                                request.getHotelId(),
                                                request.getCheckInDate(),
                                                request.getCheckOutDate(),
                                                nights);

                return availableRoomIds.stream()
                                .map(roomId -> roomRepository.findById(roomId)
                                                .map(room -> hotelMapper.toAvailabilityResponse(
                                                                room,
                                                                request.getCheckInDate(),
                                                                request.getCheckOutDate(),
                                                                true))
                                                .orElse(null))
                                .filter(java.util.Objects::nonNull)
                                .collect(Collectors.toList());
        }

        @Transactional
        public void blockRoom(String roomId,
                        String hotelId,
                        LocalDate checkIn,
                        LocalDate checkOut,
                        String reservationId) {

                log.info("Blocking room roomId={} reservationId={}",
                                roomId, reservationId);

                long unavailable = availabilityRepository
                                .countUnavailableDates(roomId, checkIn, checkOut);

                if (unavailable > 0) {
                        throw new BusinessRuleException(
                                        "ROOM_NOT_AVAILABLE",
                                        "Room is not available for the selected dates");
                }

                int updated = availabilityRepository.updateAvailabilityStatus(
                                roomId, checkIn, checkOut,
                                RoomStatus.RESERVED, reservationId);

                log.info("Blocked {} availability slots for roomId={}",
                                updated, roomId);

                // Publish room reserved event
                Room room = roomRepository.findById(roomId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Room", roomId));

                eventPublisher.publishRoomReserved(room, hotelId,
                                reservationId, checkIn, checkOut);
        }

        @Transactional
        public void releaseRoom(String roomId,
                        LocalDate checkIn,
                        LocalDate checkOut,
                        String reservationId,
                        String reason) {

                log.info("Releasing room roomId={} reservationId={}",
                                roomId, reservationId);

                long reservedCount = availabilityRepository
                        .countUnavailableDates(roomId, checkIn, checkOut);

                if (reservedCount == 0) {
                        log.warn("Room already released roomId={} "
                         + "reservationId={} — skipping duplicate",
                       roomId, reservationId);
                        return;  
                }

                availabilityRepository.updateAvailabilityStatus(
                                roomId, checkIn, checkOut,
                                RoomStatus.AVAILABLE, null);

                Room room = roomRepository.findById(roomId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Room", roomId));

                eventPublisher.publishRoomReleased(room, reservationId,
                                checkIn, checkOut, reason);
        }

        private Hotel findActiveHotel(String hotelId) {
                return hotelRepository
                                .findByIdAndStatus(hotelId, HotelStatus.ACTIVE)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Hotel", hotelId));
        }
}