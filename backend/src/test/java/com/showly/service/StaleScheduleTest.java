package com.showly.service;

import com.showly.TestFixtures;
import com.showly.repo.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StaleScheduleTest {
    @Autowired TestFixtures fixtures;
    @Autowired ShowtimeRepository showtimeRepo;
    @Autowired CityRepository cityRepo;
    @Autowired MovieRepository movieRepo;
    @Autowired EventRepository eventRepo;
    @Autowired VenueRepository venueRepo;
    @Autowired ScreenRepository screenRepo;
    @Autowired SeatRepository seatRepo;
    @Autowired ShowSeatRepository showSeatRepo;
    @Autowired TicketTierRepository tierRepo;

    @Test
    void agedOutScheduleIsShiftedIntoTheFuture() {
        fixtures.seatedShowtime();

        // a seeded schedule left alone for a couple of days: nothing left to book
        showtimeRepo.shiftAllSeconds(-172800);
        assertEquals(0, showtimeRepo.countStartingAfter(Instant.now()));

        new DataSeeder(cityRepo, movieRepo, eventRepo, venueRepo, screenRepo, seatRepo,
                showtimeRepo, showSeatRepo, tierRepo).refreshStaleSchedule();

        assertTrue(showtimeRepo.countStartingAfter(Instant.now()) > 0,
                "a stale schedule must be moved back into the future");
    }
}
