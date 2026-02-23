package com.hrs.hotel.management.domain.repository;

import com.hrs.hotel.management.domain.entity.Hotel;
import com.hrs.hotel.management.domain.enums.HotelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HotelRepository extends JpaRepository<Hotel, String> {

    Page<Hotel> findByStatus(HotelStatus status, Pageable pageable);

    Page<Hotel> findByCityAndStatus(
            String city, HotelStatus status, Pageable pageable);

    Optional<Hotel> findByIdAndStatus(String id, HotelStatus status);
}