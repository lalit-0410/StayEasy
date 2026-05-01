package com.PG.Stay.dto;

import com.PG.Stay.Entity.Booking;
import com.PG.Stay.Entity.PgListing;
import com.PG.Stay.Entity.User;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Enriched booking response — includes user name, PG title, owner contact.
 * Avoids the frontend having to make multiple calls just to display a booking.
 */
@Data
public class BookingDetailDto {

        private Long   bookingId;
        private String status;       // PENDING | CONFIRMED | REJECTED | CANCELLED
        private LocalDate bookingDate;
        private String message;
        private LocalDateTime createdAt;

        // User (tenant) info
        private Long   userId;
        private String userName;
        private String userEmail;
        private String userPhone;

        // PG info
        private Long   pgId;
        private String pgTitle;
        private String pgCity;
        private String pgArea;
        private String pgAddress;

        // Owner info
        private Long   ownerId;
        private String ownerName;
        private String ownerEmail;
        private String ownerPhone;

        /** Build an enriched DTO from a Booking + its PG + user + owner */
        public static BookingDetailDto from(Booking b, User user, PgListing pg, User owner) {
            BookingDetailDto dto = new BookingDetailDto();
            dto.setBookingId(b.getId());
            dto.setStatus(b.getStatus());
            dto.setBookingDate(b.getBookingDate());
            dto.setMessage(b.getMessage());
            dto.setCreatedAt(b.getCreatedAt());

            dto.setUserId(user.getId());
            dto.setUserName(user.getName());
            dto.setUserEmail(user.getEmail());
            dto.setUserPhone(user.getPhone());

            dto.setPgId(pg.getId());
            dto.setPgTitle(pg.getTitle());
            dto.setPgCity(pg.getCity());
            dto.setPgArea(pg.getArea());
            dto.setPgAddress(pg.getAddress());

            dto.setOwnerId(owner.getId());
            dto.setOwnerName(owner.getName());
            dto.setOwnerEmail(owner.getEmail());
            dto.setOwnerPhone(owner.getPhone());

            return dto;
        }
    }
