package com.PG.Stay.Service;

import com.PG.Stay.Entity.Booking;
import com.PG.Stay.Entity.PgListing;
import com.PG.Stay.Entity.User;
import com.PG.Stay.Repository.BookingRepository;
import com.PG.Stay.Repository.PgListingRepository;
import com.PG.Stay.Repository.UserRepository;
import com.PG.Stay.dto.BookingDetailDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepo;

    @Autowired
    private PgListingRepository pgRepo;

    @Autowired
    private UserRepository userRepo;

    // ── USER: Create Booking ───────────────────────────────
    public BookingDetailDto createBooking(User user, Long pgId, LocalDate date, String message) {

        PgListing pg = pgRepo.findById(pgId)
                .orElseThrow(() -> new RuntimeException("PG not found."));

        if (!"APPROVED".equals(pg.getStatus())) {
            throw new RuntimeException("Cannot book a PG that is not approved.");
        }

        Booking booking = Booking.builder()
                .userId(user.getId())
                .pgId(pgId)
                .bookingDate(date)
                .message(message)
                .status("PENDING")
                .build();

        bookingRepo.save(booking);

        User owner = userRepo.findById(pg.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found."));

        return BookingDetailDto.from(booking, user, pg, owner);
    }

    // ── USER: View My Bookings ─────────────────────────────
    public List<BookingDetailDto> getMyBookings(Long userId) {
        return bookingRepo.findByUserId(userId)
                .stream()
                .map(this::enrich)
                .toList();
    }

    // ── USER: Cancel Booking ───────────────────────────────
    public BookingDetailDto cancelBooking(Long bookingId, Long userId) {

        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied.");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Booking already cancelled.");
        }

        booking.setStatus("CANCELLED");

        return enrich(bookingRepo.save(booking));
    }

    // ── OWNER: View Bookings for Their PGs ─────────────────
    public List<BookingDetailDto> getBookingsForOwner(Long ownerId) {
        return pgRepo.findByOwnerId(ownerId)
                .stream()
                .flatMap(pg -> bookingRepo.findByPgId(pg.getId()).stream())
                .map(this::enrich)
                .toList();
    }

    // ── OWNER: Confirm Booking ─────────────────────────────
    public BookingDetailDto confirmBooking(Long bookingId, Long ownerId) {

        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        PgListing pg = pgRepo.findById(booking.getPgId())
                .orElseThrow(() -> new RuntimeException("PG not found."));

        if (!pg.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Access denied.");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Cannot confirm cancelled booking.");
        }

        booking.setStatus("CONFIRMED");

        return enrich(bookingRepo.save(booking));
    }

    // ── OWNER: Reject Booking ──────────────────────────────
    public BookingDetailDto rejectBooking(Long bookingId, Long ownerId) {

        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        PgListing pg = pgRepo.findById(booking.getPgId())
                .orElseThrow(() -> new RuntimeException("PG not found."));

        if (!pg.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Access denied.");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Booking already cancelled.");
        }

        booking.setStatus("REJECTED");

        return enrich(bookingRepo.save(booking));
    }

    // ── ADMIN: Get All Bookings ────────────────────────────
    public List<BookingDetailDto> getAllBookings() {
        return bookingRepo.findAll()
                .stream()
                .map(this::enrich)
                .toList();
    }

    // ── Helper Method ──────────────────────────────────────
    private BookingDetailDto enrich(Booking booking) {

        User user = userRepo.findById(booking.getUserId()).orElse(null);
        PgListing pg = pgRepo.findById(booking.getPgId()).orElse(null);
        User owner = (pg != null)
                ? userRepo.findById(pg.getOwnerId()).orElse(null)
                : null;

        if (user == null || pg == null || owner == null) {
            BookingDetailDto dto = new BookingDetailDto();
            dto.setBookingId(booking.getId());
            dto.setUserId(booking.getUserId());
            dto.setPgId(booking.getPgId());
            dto.setStatus(booking.getStatus());
            dto.setBookingDate(booking.getBookingDate());
            dto.setMessage(booking.getMessage());
            dto.setCreatedAt(booking.getCreatedAt());
            return dto;
        }

        return BookingDetailDto.from(booking, user, pg, owner);
    }
}