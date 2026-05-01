package com.PG.Stay.Service;
import com.PG.Stay.Entity.PgListing;
import com.PG.Stay.Entity.User;
import com.PG.Stay.Repository.PgListingRepository;
import com.PG.Stay.Repository.UserRepository;
import com.PG.Stay.dto.PgResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class PgService {

    @Autowired private PgListingRepository pgRepo;
    @Autowired private UserRepository userRepo;

    @Value("${app.upload.dir}")
    private String uploadDir;

    // ── helpers ───────────────────────────────────────────────

    /** Convert a PgListing entity to a PgResponseDto (with owner name). */
    private PgResponseDto toDto(PgListing pg) {
        User owner = userRepo.findById(pg.getOwnerId()).orElse(null);
        return PgResponseDto.from(pg, owner);
    }

    private List<PgResponseDto> toDtoList(List<PgListing> pgs) {
        return pgs.stream().map(this::toDto).toList();
    }

    // ── PUBLIC ────────────────────────────────────────────────

    public List<PgResponseDto> getApproved() {
        return toDtoList(pgRepo.findByStatus("APPROVED"));
    }

    public PgResponseDto getById(Long id) {
        PgListing pg = pgRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("PG not found."));
        return toDto(pg);
    }

    public List<PgResponseDto> search(String city, BigDecimal minRent, BigDecimal maxRent,
                                      String roomType, String facility) {
        return toDtoList(pgRepo.search(
                (city     != null && city.isBlank())     ? null : city,
                minRent,
                maxRent,
                (roomType != null && roomType.isBlank()) ? null : roomType,
                (facility != null && facility.isBlank()) ? null : facility
        ));
    }

    // ── OWNER ─────────────────────────────────────────────────

    public PgResponseDto addPg(User owner, String title, String city, String area,
                               String address, BigDecimal rent, String roomType,
                               String facilities, String description, MultipartFile image) {

        String imageUrl = (image != null && !image.isEmpty()) ? saveImage(image) : null;

        PgListing pg = PgListing.builder()
                .title(title).city(city).area(area).address(address)
                .rent(rent).roomType(roomType.toUpperCase())
                .facilities(facilities).description(description)
                .imageUrl(imageUrl).ownerId(owner.getId())
                .status("PENDING")
                .build();

        return toDto(pgRepo.save(pg));
    }

    public PgResponseDto updatePg(Long pgId, User owner, String title, String city,
                                  String area, String address, BigDecimal rent,
                                  String roomType, String facilities, String description,
                                  MultipartFile image) {

        PgListing pg = pgRepo.findById(pgId)
                .orElseThrow(() -> new RuntimeException("PG not found."));
        if (!pg.getOwnerId().equals(owner.getId())) {
            throw new RuntimeException("Access denied.");
        }

        pg.setTitle(title);           pg.setCity(city);
        pg.setArea(area);             pg.setAddress(address);
        pg.setRent(rent);             pg.setRoomType(roomType.toUpperCase());
        pg.setFacilities(facilities); pg.setDescription(description);
        pg.setStatus("PENDING");      pg.setAdminRemark(null);

        if (image != null && !image.isEmpty()) {
            pg.setImageUrl(saveImage(image));
        }
        return toDto(pgRepo.save(pg));
    }

    public void deletePg(Long pgId, User owner) {
        PgListing pg = pgRepo.findById(pgId)
                .orElseThrow(() -> new RuntimeException("PG not found."));
        if (!pg.getOwnerId().equals(owner.getId())) {
            throw new RuntimeException("Access denied.");
        }
        pgRepo.delete(pg);
    }

    public List<PgResponseDto> getMyListings(Long ownerId) {
        return toDtoList(pgRepo.findByOwnerId(ownerId));
    }

    // ── ADMIN ─────────────────────────────────────────────────

    public List<PgResponseDto> getPending() {
        return toDtoList(pgRepo.findByStatus("PENDING"));
    }

    public List<PgResponseDto> getAll() {
        return toDtoList(pgRepo.findAll());
    }

    public PgResponseDto approve(Long id) {
        PgListing pg = pgRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("PG not found."));
        pg.setStatus("APPROVED");
        pg.setAdminRemark(null);
        return toDto(pgRepo.save(pg));
    }

    public PgResponseDto reject(Long id, String remark) {
        PgListing pg = pgRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("PG not found."));
        pg.setStatus("REJECTED");
        pg.setAdminRemark(remark);
        return toDto(pgRepo.save(pg));
    }

    public long countByStatus(String status) {
        return pgRepo.countByStatus(status);
    }

    // ── image upload ──────────────────────────────────────────

    private String saveImage(MultipartFile file) {
        try {
            Path dir = Paths.get(uploadDir);
            if (!Files.exists(dir)) Files.createDirectories(dir);
            String orig = file.getOriginalFilename();
            String ext  = (orig != null && orig.contains("."))
                    ? orig.substring(orig.lastIndexOf('.')) : ".jpg";
            String name = UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), dir.resolve(name),
                    StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + name;
        } catch (IOException e) {
            throw new RuntimeException("Image upload failed: " + e.getMessage());
        }
    }
}