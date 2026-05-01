package com.PG.Stay.dto;

import com.PG.Stay.Entity.PgListing;
import com.PG.Stay.Entity.User;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PgResponseDto — enriched PG data sent to the frontend.
 * Includes ownerName, ownerEmail, ownerPhone so the frontend
 * never has to make a second API call to get owner details.
 */
@Data
public class PgResponseDto {

    private Long        id;
    private String      title;
    private String      city;
    private String      area;
    private String      address;
    private BigDecimal  rent;
    private String      roomType;
    private String      facilities;
    private String      description;
    private String      imageUrl;
    private String      status;
    private String      adminRemark;

    // Owner details (safe subset — no password)
    private Long        ownerId;
    private String      ownerName;
    private String      ownerEmail;
    private String      ownerPhone;

    private LocalDateTime createdAt;

    /** Build from entity + owner user */
    public static PgResponseDto from(PgListing pg, User owner) {
        PgResponseDto dto = new PgResponseDto();
        dto.setId(pg.getId());
        dto.setTitle(pg.getTitle());
        dto.setCity(pg.getCity());
        dto.setArea(pg.getArea());
        dto.setAddress(pg.getAddress());
        dto.setRent(pg.getRent());
        dto.setRoomType(pg.getRoomType());
        dto.setFacilities(pg.getFacilities());
        dto.setDescription(pg.getDescription());
        dto.setImageUrl(pg.getImageUrl());
        dto.setStatus(pg.getStatus());
        dto.setAdminRemark(pg.getAdminRemark());
        dto.setCreatedAt(pg.getCreatedAt());

        if (owner != null) {
            dto.setOwnerId(owner.getId());
            dto.setOwnerName(owner.getName());
            dto.setOwnerEmail(owner.getEmail());
            dto.setOwnerPhone(owner.getPhone());
        }
        return dto;
    }
}