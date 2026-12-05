package com.showly.service;

import com.showly.entity.*;
import com.showly.repo.*;
import com.showly.web.ApiException;
import com.showly.web.Dtos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {
    public static final int MAX_SEATS_PER_BOOKING = 10;
    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final ShowtimeRepository showtimeRepo;
    private final ShowSeatRepository showSeatRepo;
    private final TicketTierRepository tierRepo;
    private final BookingRepository bookingRepo;
    private final BookingSeatRepository bookingSeatRepo;
    private final BookingTierRepository bookingTierRepo;
    private final long holdTtlSeconds;
    private final SecureRandom random = new SecureRandom();

    public BookingService(ShowtimeRepository showtimeRepo, ShowSeatRepository showSeatRepo,
                          TicketTierRepository tierRepo, BookingRepository bookingRepo,
                          BookingSeatRepository bookingSeatRepo, BookingTierRepository bookingTierRepo,
                          @Value("${showly.hold-ttl-seconds:600}") long holdTtlSeconds) {
        this.showtimeRepo = showtimeRepo; this.showSeatRepo = showSeatRepo; this.tierRepo = tierRepo;
        this.bookingRepo = bookingRepo; this.bookingSeatRepo = bookingSeatRepo;
        this.bookingTierRepo = bookingTierRepo;
        this.holdTtlSeconds = holdTtlSeconds;
    }

    /**
     * Places a time-limited hold on the requested seats/tickets inside one transaction.
     * Seat rows (or tier rows) are locked with SELECT ... FOR UPDATE, so concurrent
     * requests for the same inventory serialize: exactly one wins.
     */
    @Transactional
    public Booking createHold(Dtos.HoldRequest req) {
        Showtime showtime = showtimeRepo.findById(req.showtimeId())
                .orElseThrow(() -> new ApiException(404, "Show not found"));
        if (showtime.getStartsAt().isBefore(Instant.now())) {
            throw new ApiException(409, "This show has already started");
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(holdTtlSeconds);
        long amount = 0;
        List<ShowSeat> lockedSeats = new ArrayList<>();
        List<BookingTier> tierLines = new ArrayList<>();

        if (Showtime.SEATED.equals(showtime.getSeatingType())) {
            if (req.showSeatIds() == null || req.showSeatIds().isEmpty()) {
                throw new ApiException(400, "Select at least one seat");
            }
            if (req.showSeatIds().size() > MAX_SEATS_PER_BOOKING) {
                throw new ApiException(400, "At most " + MAX_SEATS_PER_BOOKING + " seats per booking");
            }
            List<Long> ids = req.showSeatIds().stream().distinct().sorted().toList();
            lockedSeats = showSeatRepo.lockByShowtimeAndIds(showtime.getId(), ids);
            if (lockedSeats.size() != ids.size()) {
                throw new ApiException(400, "Some seats do not belong to this show");
            }
            for (ShowSeat ss : lockedSeats) {
                if (!ss.isEffectivelyAvailable(now)) {
                    Seat s = ss.getSeat();
                    throw new ApiException(409, "Seat " + s.getRowLabel() + s.getSeatNo() + " was just taken. Pick another.");
                }
                amount += ss.getSeat().getPricePaise();
            }
        } else {
            if (req.tiers() == null || req.tiers().isEmpty()) {
                throw new ApiException(400, "Select at least one ticket");
            }
            for (Dtos.TierQty tq : req.tiers()) {
                if (tq.qty() == null || tq.qty() < 1 || tq.qty() > MAX_SEATS_PER_BOOKING) {
                    throw new ApiException(400, "Quantity must be between 1 and " + MAX_SEATS_PER_BOOKING);
                }
                TicketTier tier = tierRepo.lockById(tq.tierId())
                        .orElseThrow(() -> new ApiException(404, "Ticket tier not found"));
                if (!tier.getShowtime().getId().equals(showtime.getId())) {
                    throw new ApiException(400, "Ticket tier does not belong to this show");
                }
                if (tier.remaining() < tq.qty()) {
                    throw new ApiException(409, tier.getName() + " has only " + tier.remaining() + " left");
                }
                tier.addSold(tq.qty());
                amount += (long) tier.getPricePaise() * tq.qty();
                tierLines.add(new BookingTier(null, tier.getId(), tq.qty(), tier.getPricePaise()));
            }
        }

        Booking booking = new Booking(newCode(), showtime, req.name().trim(), req.email().trim().toLowerCase(),
                req.phone(), amount, expiresAt);
        booking = bookingRepo.save(booking);

        for (ShowSeat ss : lockedSeats) {
            ss.hold(booking.getId(), expiresAt);
            bookingSeatRepo.save(new BookingSeat(booking.getId(), ss.getId()));
        }
        for (BookingTier line : tierLines) {
            bookingTierRepo.save(new BookingTier(booking.getId(), line.getTierId(), line.getQty(), line.getUnitPricePaise()));
        }
        return booking;
    }

    private String newCode() {
        StringBuilder sb = new StringBuilder("SHW");
        for (int i = 0; i < 7; i++) sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        return sb.toString();
    }

    /** Releases seats and tier capacity from PENDING bookings whose hold expired. */
    @Transactional
    public int releaseExpired() {
        List<Booking> expired = bookingRepo.findByStatusAndExpiresAtBefore(Booking.PENDING, Instant.now());
        for (Booking b : expired) {
            b.expire();
            bookingSeatRepo.deleteByBookingId(b.getId());
            showSeatRepo.releaseByBooking(b.getId());
            for (BookingTier line : bookingTierRepo.findByBookingId(b.getId())) {
                tierRepo.lockById(line.getTierId()).ifPresent(t -> t.addSold(-line.getQty()));
            }
        }
        return expired.size();
    }
}
