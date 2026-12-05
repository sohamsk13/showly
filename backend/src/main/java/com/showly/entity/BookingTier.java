package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "booking_tier")
public class BookingTier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "booking_id", nullable = false)
    private Long bookingId;
    @Column(name = "tier_id", nullable = false)
    private Long tierId;
    @Column(nullable = false)
    private Integer qty;
    @Column(nullable = false)
    private Integer unitPricePaise;

    protected BookingTier() {}
    public BookingTier(Long bookingId, Long tierId, Integer qty, Integer unitPricePaise) {
        this.bookingId = bookingId; this.tierId = tierId; this.qty = qty; this.unitPricePaise = unitPricePaise;
    }
    public Long getBookingId() { return bookingId; }
    public Long getTierId() { return tierId; }
    public Integer getQty() { return qty; }
    public Integer getUnitPricePaise() { return unitPricePaise; }
}
