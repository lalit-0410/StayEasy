package com.PG.Stay.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Booking {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private Long userId;

        @Column(nullable = false)
        private Long pgId;

        @Column(nullable = false)
        private LocalDate bookingDate;

        @Builder.Default
        private String status = "PENDING"; // PENDING | CONFIRMED | REJECTED | CANCELLED

        private String message;

        @Builder.Default
        private LocalDateTime createdAt = LocalDateTime.now();
}