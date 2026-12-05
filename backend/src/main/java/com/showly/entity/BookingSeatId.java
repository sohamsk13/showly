package com.showly.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class BookingSeatId implements Serializable {
    @Column(name = "booking_id")
    private Long bookingId;
    @Column(name = "show_seat_id")
    private Long showSeatId;

    protected BookingSeatId() {}
    public BookingSeatId(Long bookingId, Long showSeatId) { this.bookingId = bookingId; this.showSeatId = showSeatId; }
    public Long getBookingId() { return bookingId; }
    public Long getShowSeatId() { return showSeatId; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingSeatId that)) return false;
        return Objects.equals(bookingId, that.bookingId) && Objects.equals(showSeatId, that.showSeatId);
    }
    @Override public int hashCode() { return Objects.hash(bookingId, showSeatId); }
}
