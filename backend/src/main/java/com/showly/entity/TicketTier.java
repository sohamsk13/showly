package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_tier")
public class TicketTier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private Integer pricePaise;
    @Column(nullable = false)
    private Integer capacity;
    @Column(nullable = false)
    private Integer sold = 0;

    protected TicketTier() {}
    public TicketTier(Showtime showtime, String name, Integer pricePaise, Integer capacity) {
        this.showtime = showtime; this.name = name; this.pricePaise = pricePaise; this.capacity = capacity;
    }
    public Long getId() { return id; }
    public Showtime getShowtime() { return showtime; }
    public String getName() { return name; }
    public Integer getPricePaise() { return pricePaise; }
    public Integer getCapacity() { return capacity; }
    public Integer getSold() { return sold; }
    public int remaining() { return capacity - sold; }
    public void addSold(int qty) { this.sold += qty; }
}
