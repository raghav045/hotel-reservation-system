package com.hrs.hotel.management.domain.entity;

import com.hrs.hotel.management.domain.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "room_availability", uniqueConstraints = @UniqueConstraint(columnNames = { "room_id", "date" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomAvailability {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "room_id", nullable = false)
    private String roomId;

    @Column(name = "hotel_id", nullable = false)
    private String hotelId;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RoomStatus status = RoomStatus.AVAILABLE;

    // Set when room is reserved — links to reservation
    private String reservationId;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}