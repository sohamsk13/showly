package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "booking_seat")
public class BookingSeat {
    @EmbeddedId
    private BookingSeatId id;

    protected BookingSeat() {}
    public BookingSeat(Long bookingId, Long showSeatId) { this.id = new BookingSeatId(bookingId, showSeatId); }
    public Long getBookingId() { return id.getBookingId(); }
    public Long getShowSeatId() { return id.getShowSeatId(); }
}
