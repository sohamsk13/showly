package com.showly;

import com.showly.entity.*;
import com.showly.repo.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class TestFixtures {
    private final CityRepository cityRepo;
    private final MovieRepository movieRepo;
    private final VenueRepository venueRepo;
    private final ScreenRepository screenRepo;
    private final SeatRepository seatRepo;
    private final ShowtimeRepository showtimeRepo;
    private final ShowSeatRepository showSeatRepo;
    private final TicketTierRepository tierRepo;
    private final EventRepository eventRepo;

    public TestFixtures(CityRepository cityRepo, MovieRepository movieRepo, VenueRepository venueRepo,
                        ScreenRepository screenRepo, SeatRepository seatRepo,
                        ShowtimeRepository showtimeRepo, ShowSeatRepository showSeatRepo,
                        TicketTierRepository tierRepo, EventRepository eventRepo) {
        this.cityRepo = cityRepo; this.movieRepo = movieRepo; this.venueRepo = venueRepo;
        this.screenRepo = screenRepo; this.seatRepo = seatRepo; this.showtimeRepo = showtimeRepo;
        this.showSeatRepo = showSeatRepo; this.tierRepo = tierRepo; this.eventRepo = eventRepo;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Showtime seatedShowtime() {
        City city = cityRepo.save(new City("Testville-" + System.nanoTime()));
        Movie movie = movieRepo.save(new Movie("Test Film", "x", "Hindi", "Drama", 100, "U",
                null, null, "1,2"));
        Venue venue = venueRepo.save(new Venue(city, "Test Cinema", "Area", "CINEMA"));
        Screen screen = screenRepo.save(new Screen(venue, "Screen 1"));
        List<Seat> seats = List.of(
                seatRepo.save(new Seat(screen, "A", 1, "Classic", 18000)),
                seatRepo.save(new Seat(screen, "A", 2, "Classic", 18000)),
                seatRepo.save(new Seat(screen, "B", 1, "Prime", 26000)));
        Showtime st = showtimeRepo.save(Showtime.forMovie(movie, screen, Instant.now().plusSeconds(3600)));
        for (Seat seat : seats) showSeatRepo.save(new ShowSeat(st, seat));
        return st;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TicketTier gaTier(int capacity) {
        City city = cityRepo.save(new City("Gaville-" + System.nanoTime()));
        Venue venue = venueRepo.save(new Venue(city, "Test Arena", "Area", "EVENT"));
        Event event = eventRepo.save(new Event("Test Gig", "Music", "Artist", "x", "English", 90, "1,2", city));
        Showtime st = showtimeRepo.save(Showtime.forEvent(event, venue, Instant.now().plusSeconds(3600)));
        return tierRepo.save(new TicketTier(st, "General", 50000, capacity));
    }
}
