package com.PG.Stay.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pg_listings")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PgListing {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        // ── Every String field must have an explicit columnDefinition ──
        // Without it, some Hibernate + PostgreSQL combos map String → bytea
        // which causes "function lower(bytea) does not exist" errors.

        @Column(nullable = false, columnDefinition = "VARCHAR(200)")
        private String title;

        @Column(nullable = false, columnDefinition = "VARCHAR(100)")
        private String city;

        @Column(nullable = false, columnDefinition = "VARCHAR(100)")
        private String area;

        @Column(nullable = false, columnDefinition = "TEXT")
        private String address;

        @Column(nullable = false)
        private BigDecimal rent;

        @Column(nullable = false, columnDefinition = "VARCHAR(10)")
        private String roomType;       // SINGLE | DOUBLE | TRIPLE

        @Column(columnDefinition = "TEXT")
        private String facilities;     // Comma-separated: "WiFi,Food,AC"

        @Column(columnDefinition = "TEXT")
        private String description;

        @Column(columnDefinition = "VARCHAR(500)")
        private String imageUrl;

        @Column(nullable = false, columnDefinition = "VARCHAR(10)")
        @Builder.Default
        private String status = "PENDING";  // PENDING | APPROVED | REJECTED

        @Column(columnDefinition = "TEXT")
        private String adminRemark;

        @Column(nullable = false)
        private Long ownerId;

        @Builder.Default
        private LocalDateTime createdAt = LocalDateTime.now();
}