package com.showly.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "show_seat")
public class ShowSeat {
    public static final String AVAILABLE = "AVAILABLE";
    public static final String HELD = "HELD";
    public static final String BOOKED = "BOOKED";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;
    @Column(nullable = false)
    private String status = AVAILABLE;
    @Column(name = "booking_id")
    private Long bookingId;
    @Column(name = "hold_expires_at")
    private Instant holdExpiresAt;

    protected ShowSeat() {}
    public ShowSeat(Showtime showtime, Seat seat) { this.showtime = showtime; this.seat = seat; }
    public Long getId() { return id; }
    public Showtime getShowtime() { return showtime; }
    public Seat getSeat() { return seat; }
    public String getStatus() { return status; }
    public Long getBookingId() { return bookingId; }
    public Instant getHoldExpiresAt() { return holdExpiresAt; }
    public void hold(Long bookingId, Instant expiresAt) {
        this.status = HELD; this.bookingId = bookingId; this.holdExpiresAt = expiresAt;
    }
    public void book() { this.status = BOOKED; this.holdExpiresAt = null; }
    public void release() { this.status = AVAILABLE; this.bookingId = null; this.holdExpiresAt = null; }
    public boolean isEffectivelyAvailable(Instant now) {
        return AVAILABLE.equals(status) || (HELD.equals(status) && holdExpiresAt != null && holdExpiresAt.isBefore(now));
    }
}
