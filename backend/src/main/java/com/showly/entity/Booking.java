package com.showly.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "booking")
public class Booking {
    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String EXPIRED = "EXPIRED";
    public static final String CANCELLED = "CANCELLED";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String code;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;
    @Column(nullable = false)
    private String customerName;
    @Column(nullable = false)
    private String email;
    private String phone;
    @Column(nullable = false)
    private Long amountPaise;
    @Column(nullable = false)
    private String status;
    @Column(nullable = false)
    private Instant expiresAt;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
    private Instant confirmedAt;

    protected Booking() {}
    public Booking(String code, Showtime showtime, String customerName, String email, String phone,
                   Long amountPaise, Instant expiresAt) {
        this.code = code; this.showtime = showtime; this.customerName = customerName; this.email = email;
        this.phone = phone; this.amountPaise = amountPaise; this.expiresAt = expiresAt; this.status = PENDING;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public Showtime getShowtime() { return showtime; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Long getAmountPaise() { return amountPaise; }
    public String getStatus() { return status; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getConfirmedAt() { return confirmedAt; }
    public void confirm() { this.status = CONFIRMED; this.confirmedAt = Instant.now(); }
    public void expire() { this.status = EXPIRED; }
    public void cancel() { this.status = CANCELLED; }
}
