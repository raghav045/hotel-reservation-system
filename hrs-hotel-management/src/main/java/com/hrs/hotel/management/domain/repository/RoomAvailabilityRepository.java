package com.hrs.hotel.management.domain.repository;

import com.hrs.hotel.management.domain.entity.RoomAvailability;
import com.hrs.hotel.management.domain.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityRepository
        extends JpaRepository<RoomAvailability, String> {

    List<RoomAvailability> findByRoomIdAndDateBetween(
            String roomId,
            LocalDate startDate,
            LocalDate endDate);

    // Check if room is available for entire date range
    @Query("""
            SELECT COUNT(ra) FROM RoomAvailability ra
            WHERE ra.roomId = :roomId
            AND ra.date >= :checkIn
            AND ra.date < :checkOut
            AND ra.status != 'AVAILABLE'
            """)
    long countUnavailableDates(
            @Param("roomId") String roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut);

    // Find available rooms in a hotel for date range
    @Query("""
            SELECT DISTINCT ra.roomId FROM RoomAvailability ra
            WHERE ra.hotelId = :hotelId
            AND ra.date >= :checkIn
            AND ra.date < :checkOut
            AND ra.status = 'AVAILABLE'
            GROUP BY ra.roomId
            HAVING COUNT(ra.date) = :numberOfNights
            """)
    List<String> findAvailableRoomIds(
            @Param("hotelId") String hotelId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("numberOfNights") long numberOfNights);

    @Modifying
    @Query("""
            UPDATE RoomAvailability ra
            SET ra.status = :status,
                ra.reservationId = :reservationId,
                ra.updatedAt = CURRENT_TIMESTAMP
            WHERE ra.roomId = :roomId
            AND ra.date >= :checkIn
            AND ra.date < :checkOut
            """)
    int updateAvailabilityStatus(
            @Param("roomId") String roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("status") RoomStatus status,
            @Param("reservationId") String reservationId);

    boolean existsByRoomIdAndDate(String roomId, LocalDate date);
}