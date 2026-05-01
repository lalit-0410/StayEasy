package com.PG.Stay.Controller;
import com.PG.Stay.Entity.User;
import com.PG.Stay.Service.BookingService;
import com.PG.Stay.Session.SessionStore;
import com.PG.Stay.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/booking")
@CrossOrigin(origins = "*")
public class BookingController {

        @Autowired private BookingService bookingService;
        @Autowired private SessionStore sessionStore;

        // ── USER: create booking ──────────────────────────────────
        // POST /api/booking/create
        // Body: { pgId, bookingDate, message }
        @PostMapping("/create")
        public ResponseEntity<ApiResponse> create(
                @RequestHeader("X-Auth-Token") String token,
                @RequestBody Map<String, String> body) {

            User user = requireRole(token, "USER");
            if (user == null) return forbidden();
            try {
                Long pgId     = Long.parseLong(body.get("pgId"));
                LocalDate date = LocalDate.parse(body.get("bookingDate"));
                String message = body.get("message");
                return ResponseEntity.ok(ApiResponse.ok(
                        "Booking request sent! Waiting for owner approval.",
                        bookingService.createBooking(user, pgId, date, message)));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
            }
        }

        // ── USER: view own bookings ───────────────────────────────
        // GET /api/booking/my-bookings
        @GetMapping("/my-bookings")
        public ResponseEntity<ApiResponse> myBookings(
                @RequestHeader("X-Auth-Token") String token) {
            User user = sessionStore.getUser(token);
            if (user == null) return forbidden();
            return ResponseEntity.ok(ApiResponse.ok(bookingService.getMyBookings(user.getId())));
        }

        // ── USER: cancel own booking ──────────────────────────────
        // PUT /api/booking/cancel/{id}
        @PutMapping("/cancel/{id}")
        public ResponseEntity<ApiResponse> cancel(
                @RequestHeader("X-Auth-Token") String token,
                @PathVariable Long id) {
            User user = requireRole(token, "USER");
            if (user == null) return forbidden();
            try {
                return ResponseEntity.ok(ApiResponse.ok("Booking cancelled.",
                        bookingService.cancelBooking(id, user.getId())));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
            }
        }

        // ── OWNER: get all bookings for their PGs ─────────────────
        // GET /api/booking/owner-requests
        @GetMapping("/owner-requests")
        public ResponseEntity<ApiResponse> ownerRequests(
                @RequestHeader("X-Auth-Token") String token) {
            User owner = requireRole(token, "OWNER");
            if (owner == null) return forbidden();
            return ResponseEntity.ok(ApiResponse.ok(
                    bookingService.getBookingsForOwner(owner.getId())));
        }

        // ── OWNER: confirm a booking ──────────────────────────────
        // PUT /api/booking/confirm/{id}
        @PutMapping("/confirm/{id}")
        public ResponseEntity<ApiResponse> confirm(
                @RequestHeader("X-Auth-Token") String token,
                @PathVariable Long id) {
            User owner = requireRole(token, "OWNER");
            if (owner == null) return forbidden();
            try {
                return ResponseEntity.ok(ApiResponse.ok("Booking confirmed! User has been notified.",
                        bookingService.confirmBooking(id, owner.getId())));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
            }
        }

        // ── OWNER: reject a booking ───────────────────────────────
        // PUT /api/booking/reject/{id}
        @PutMapping("/reject/{id}")
        public ResponseEntity<ApiResponse> reject(
                @RequestHeader("X-Auth-Token") String token,
                @PathVariable Long id) {
            User owner = requireRole(token, "OWNER");
            if (owner == null) return forbidden();
            try {
                return ResponseEntity.ok(ApiResponse.ok("Booking rejected.",
                        bookingService.rejectBooking(id, owner.getId())));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
            }
        }

        // ── ADMIN: view all bookings ──────────────────────────────
        // GET /api/booking/all
        @GetMapping("/all")
        public ResponseEntity<ApiResponse> all(
                @RequestHeader("X-Auth-Token") String token) {
            User user = sessionStore.getUser(token);
            if (user == null || !"ADMIN".equals(user.getRole())) return forbidden();
            return ResponseEntity.ok(ApiResponse.ok(bookingService.getAllBookings()));
        }

        // ── helpers ───────────────────────────────────────────────
        private User requireRole(String token, String role) {
            User user = sessionStore.getUser(token);
            return (user != null && user.getRole().equals(role)) ? user : null;
        }

        private ResponseEntity<ApiResponse> forbidden() {
            return ResponseEntity.status(403).body(ApiResponse.error("Access denied."));
        }
    }
