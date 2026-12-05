package com.showly.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payment")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "booking_id", nullable = false, unique = true)
    private Long bookingId;
    @Column(nullable = false)
    private String provider;
    @Column(nullable = false)
    private Long amountPaise;
    @Column(nullable = false)
    private String status;
    private String cardLast4;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Payment() {}
    public Payment(Long bookingId, String provider, Long amountPaise, String status, String cardLast4) {
        this.bookingId = bookingId; this.provider = provider; this.amountPaise = amountPaise;
        this.status = status; this.cardLast4 = cardLast4;
    }
    public Long getId() { return id; }
    public Long getBookingId() { return bookingId; }
    public String getProvider() { return provider; }
    public Long getAmountPaise() { return amountPaise; }
    public String getStatus() { return status; }
    public String getCardLast4() { return cardLast4; }
    public Instant getCreatedAt() { return createdAt; }
}
