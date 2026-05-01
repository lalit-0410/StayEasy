package com.PG.Stay.Controller;

import com.PG.Stay.Entity.User;
import com.PG.Stay.Service.PgService;
import com.PG.Stay.Session.SessionStore;
import com.PG.Stay.dto.ApiResponse;
import com.PG.Stay.dto.PgResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/pg")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class PgController {

    @Autowired private PgService pgService;
    @Autowired private SessionStore sessionStore;

    // ── PUBLIC ────────────────────────────────────────────────

    /** GET /api/pg/all  — all approved PGs with owner info */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAll() {
        try {
            List<PgResponseDto> list = pgService.getApproved();
            return ResponseEntity.ok(ApiResponse.ok(list));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to load PGs: " + e.getMessage()));
        }
    }

    /** GET /api/pg/{id}  — single PG details */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(pgService.getById(id)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET /api/pg/search
     * Params: city, minRent, maxRent, roomType, facility
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> search(
            @RequestParam(required = false) String      city,
            @RequestParam(required = false) BigDecimal  minRent,
            @RequestParam(required = false) BigDecimal  maxRent,
            @RequestParam(required = false) String      roomType,
            @RequestParam(required = false) String      facility) {
        try {
            return ResponseEntity.ok(ApiResponse.ok(
                    pgService.search(city, minRent, maxRent, roomType, facility)));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Search failed: " + e.getMessage()));
        }
    }

    // ── OWNER ─────────────────────────────────────────────────

    /** POST /api/pg/add  — multipart/form-data */
    @PostMapping("/add")
    public ResponseEntity<ApiResponse> add(
            @RequestHeader("X-Auth-Token")              String      token,
            @RequestParam                               String      title,
            @RequestParam                               String      city,
            @RequestParam                               String      area,
            @RequestParam                               String      address,
            @RequestParam                               BigDecimal  rent,
            @RequestParam                               String      roomType,
            @RequestParam(required = false)             String      facilities,
            @RequestParam(required = false)             String      description,
            @RequestParam(required = false)             MultipartFile image) {

        User owner = requireRole(token, "OWNER");
        if (owner == null) return forbidden();
        try {
            PgResponseDto pg = pgService.addPg(owner, title, city, area, address,
                    rent, roomType, facilities, description, image);
            return ResponseEntity.ok(ApiResponse.ok(
                    "PG submitted! Awaiting admin approval.", pg));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** PUT /api/pg/{id}  — update own PG */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(
            @RequestHeader("X-Auth-Token")              String      token,
            @PathVariable                               Long        id,
            @RequestParam                               String      title,
            @RequestParam                               String      city,
            @RequestParam                               String      area,
            @RequestParam                               String      address,
            @RequestParam                               BigDecimal  rent,
            @RequestParam                               String      roomType,
            @RequestParam(required = false)             String      facilities,
            @RequestParam(required = false)             String      description,
            @RequestParam(required = false)             MultipartFile image) {

        User owner = requireRole(token, "OWNER");
        if (owner == null) return forbidden();
        try {
            return ResponseEntity.ok(ApiResponse.ok("PG updated.",
                    pgService.updatePg(id, owner, title, city, area, address,
                            rent, roomType, facilities, description, image)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** DELETE /api/pg/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable                  Long   id) {
        User owner = requireRole(token, "OWNER");
        if (owner == null) return forbidden();
        try {
            pgService.deletePg(id, owner);
            return ResponseEntity.ok(ApiResponse.ok("PG deleted.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/pg/my-listings */
    @GetMapping("/my-listings")
    public ResponseEntity<ApiResponse> myListings(
            @RequestHeader("X-Auth-Token") String token) {
        User owner = requireRole(token, "OWNER");
        if (owner == null) return forbidden();
        return ResponseEntity.ok(ApiResponse.ok(pgService.getMyListings(owner.getId())));
    }

    // ── helpers ───────────────────────────────────────────────

    private User requireRole(String token, String role) {
        User u = sessionStore.getUser(token);
        return (u != null && u.getRole().equals(role)) ? u : null;
    }

    private ResponseEntity<ApiResponse> forbidden() {
        return ResponseEntity.status(403)
                .body(ApiResponse.error("Access denied. Please log in with the correct role."));
    }
}