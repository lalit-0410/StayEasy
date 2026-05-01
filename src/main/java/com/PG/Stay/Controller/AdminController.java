package com.PG.Stay.Controller;
import com.PG.Stay.Entity.User;
import com.PG.Stay.Repository.UserRepository;
import com.PG.Stay.Service.PgService;
import com.PG.Stay.Session.SessionStore;
import com.PG.Stay.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired private PgService pgService;
    @Autowired private UserRepository userRepo;
    @Autowired private SessionStore sessionStore;

    // GET /api/admin/dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> dashboard(@RequestHeader("X-Auth-Token") String token) {
        if (!isAdmin(token)) return forbidden();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers",  userRepo.findByRole("USER").size());
        stats.put("totalOwners", userRepo.findByRole("OWNER").size());
        stats.put("pendingPgs",  pgService.countByStatus("PENDING"));
        stats.put("approvedPgs", pgService.countByStatus("APPROVED"));
        stats.put("rejectedPgs", pgService.countByStatus("REJECTED"));
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    // GET /api/admin/pending
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse> pending(@RequestHeader("X-Auth-Token") String token) {
        if (!isAdmin(token)) return forbidden();
        return ResponseEntity.ok(ApiResponse.ok(pgService.getPending()));
    }

    // GET /api/admin/all-listings
    @GetMapping("/all-listings")
    public ResponseEntity<ApiResponse> allListings(@RequestHeader("X-Auth-Token") String token) {
        if (!isAdmin(token)) return forbidden();
        return ResponseEntity.ok(ApiResponse.ok(pgService.getAll()));
    }

    // PUT /api/admin/approve/{id}
    @PutMapping("/approve/{id}")
    public ResponseEntity<ApiResponse> approve(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id) {
        if (!isAdmin(token)) return forbidden();
        try {
            return ResponseEntity.ok(ApiResponse.ok("PG approved.", pgService.approve(id)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // PUT /api/admin/reject/{id}
    // Body: { "remark": "..." }
    @PutMapping("/reject/{id}")
    public ResponseEntity<ApiResponse> reject(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        if (!isAdmin(token)) return forbidden();
        try {
            String remark = (body != null) ? body.get("remark") : null;
            return ResponseEntity.ok(ApiResponse.ok("PG rejected.", pgService.reject(id, remark)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // GET /api/admin/users
    @GetMapping("/users")
    public ResponseEntity<ApiResponse> users(@RequestHeader("X-Auth-Token") String token) {
        if (!isAdmin(token)) return forbidden();
        return ResponseEntity.ok(ApiResponse.ok(userRepo.findByRole("USER")));
    }

    // GET /api/admin/owners
    @GetMapping("/owners")
    public ResponseEntity<ApiResponse> owners(@RequestHeader("X-Auth-Token") String token) {
        if (!isAdmin(token)) return forbidden();
        return ResponseEntity.ok(ApiResponse.ok(userRepo.findByRole("OWNER")));
    }

    // PUT /api/admin/users/{id}/toggle  — block or unblock
    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse> toggleUser(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id) {
        if (!isAdmin(token)) return forbidden();
        try {
            User user = userRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found."));
            if ("ADMIN".equals(user.getRole())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Cannot modify admin."));
            }
            user.setActive(!user.isActive());
            userRepo.save(user);
            return ResponseEntity.ok(ApiResponse.ok(user.isActive() ? "User unblocked." : "User blocked.", user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // DELETE /api/admin/users/{id}
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse> deleteUser(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id) {
        if (!isAdmin(token)) return forbidden();
        try {
            User user = userRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found."));
            if ("ADMIN".equals(user.getRole())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Cannot delete admin."));
            }
            userRepo.delete(user);
            return ResponseEntity.ok(ApiResponse.ok("User deleted.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private boolean isAdmin(String token) {
        User user = sessionStore.getUser(token);
        return user != null && "ADMIN".equals(user.getRole());
    }

    private ResponseEntity<ApiResponse> forbidden() {
        return ResponseEntity.status(403)
                .body(ApiResponse.error("Admin access required."));
    }
}
