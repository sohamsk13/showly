package com.showly.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "showtime")
public class Showtime {
    public static final String SEATED = "SEATED";
    public static final String GA = "GA";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "movie_id")
    private Movie movie;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "event_id")
    private Event event;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "screen_id")
    private Screen screen;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "venue_id")
    private Venue venue;
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;
    @Column(name = "seating_type", nullable = false)
    private String seatingType;

    protected Showtime() {}
    public static Showtime forMovie(Movie movie, Screen screen, Instant startsAt) {
        Showtime s = new Showtime();
        s.movie = movie; s.screen = screen; s.venue = screen.getVenue();
        s.startsAt = startsAt; s.seatingType = SEATED;
        return s;
    }
    public static Showtime forEvent(Event event, Venue venue, Instant startsAt) {
        Showtime s = new Showtime();
        s.event = event; s.venue = venue; s.startsAt = startsAt; s.seatingType = GA;
        return s;
    }
    public Long getId() { return id; }
    public Movie getMovie() { return movie; }
    public Event getEvent() { return event; }
    public Screen getScreen() { return screen; }
    public Venue getVenue() { return venue; }
    public Instant getStartsAt() { return startsAt; }
    public String getSeatingType() { return seatingType; }
}
