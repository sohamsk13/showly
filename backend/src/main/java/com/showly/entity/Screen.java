package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "screen")
public class Screen {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "venue_id")
    private Venue venue;
    @Column(nullable = false)
    private String name;

    protected Screen() {}
    public Screen(Venue venue, String name) { this.venue = venue; this.name = name; }
    public Long getId() { return id; }
    public Venue getVenue() { return venue; }
    public String getName() { return name; }
}
