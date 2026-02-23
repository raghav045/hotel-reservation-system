package com.hrs.hotel.management.domain.repository;

import com.hrs.hotel.management.domain.entity.Room;
import com.hrs.hotel.management.domain.enums.RoomStatus;
import com.hrs.hotel.management.domain.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, String> {

    List<Room> findByHotelId(String hotelId);

    List<Room> findByHotelIdAndStatus(String hotelId, RoomStatus status);

    List<Room> findByHotelIdAndRoomTypeAndStatus(
            String hotelId, RoomType roomType, RoomStatus status);

    Optional<Room> findByHotelIdAndRoomNumber(
            String hotelId, String roomNumber);

    boolean existsByHotelIdAndRoomNumber(
            String hotelId, String roomNumber);
}