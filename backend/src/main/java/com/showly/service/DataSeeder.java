package com.showly.service;

import com.showly.entity.*;
import com.showly.repo.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds a fully synthetic catalogue: fictional movies, events, venues and shows.
 * No real brand, title or venue is represented.
 */
@Component
@Profile("!test")
public class DataSeeder implements ApplicationRunner {
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final CityRepository cityRepo;
    private final MovieRepository movieRepo;
    private final EventRepository eventRepo;
    private final VenueRepository venueRepo;
    private final ScreenRepository screenRepo;
    private final SeatRepository seatRepo;
    private final ShowtimeRepository showtimeRepo;
    private final ShowSeatRepository showSeatRepo;
    private final TicketTierRepository tierRepo;

    public DataSeeder(CityRepository cityRepo, MovieRepository movieRepo, EventRepository eventRepo,
                      VenueRepository venueRepo, ScreenRepository screenRepo, SeatRepository seatRepo,
                      ShowtimeRepository showtimeRepo, ShowSeatRepository showSeatRepo,
                      TicketTierRepository tierRepo) {
        this.cityRepo = cityRepo; this.movieRepo = movieRepo; this.eventRepo = eventRepo;
        this.venueRepo = venueRepo; this.screenRepo = screenRepo; this.seatRepo = seatRepo;
        this.showtimeRepo = showtimeRepo; this.showSeatRepo = showSeatRepo; this.tierRepo = tierRepo;
    }

    /**
     * The catalogue is seeded once, relative to the day it is seeded, and never again. Left alone the
     * schedule ages out: once the last seeded day has passed, every "now showing" query returns nothing
     * and the demo looks empty. When no showtime is in the future, shift the whole schedule so the first
     * one is later today. Bookings move with their showtime; nothing is deleted.
     */
    void refreshStaleSchedule() {
        Instant now = Instant.now();
        if (showtimeRepo.countStartingAfter(now) > 0) return;
        Instant earliest = showtimeRepo.findEarliestStart();
        if (earliest == null) return;
        Instant target = LocalDate.now(ZONE).atTime(18, 0).atZone(ZONE).toInstant();
        long seconds = Duration.between(earliest, target).getSeconds();
        if (seconds <= 0) return;
        showtimeRepo.shiftAllSeconds(seconds);
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (cityRepo.count() > 0) { refreshStaleSchedule(); return; }

        City pune = cityRepo.save(new City("Pune"));
        City mumbai = cityRepo.save(new City("Mumbai"));
        City bengaluru = cityRepo.save(new City("Bengaluru"));

        List<Movie> movies = List.of(
            movie("Raag Aur Roshni", "A fading classical singer mentors a street busker whose voice could carry her legacy, if his stage fright does not silence him first.", "Hindi", "Musical Drama", 142, "U", "8.4", "220,280"),
            movie("Koyta: Ek Sangharsh", "A young farmer in the Sahyadris takes on a land syndicate after his village's water source is sold off.", "Marathi", "Action Drama", 138, "UA", "8.1", "160,200"),
            movie("The Last Local", "A motorman on Mumbai's final train of the night finds a bag that six strangers are willing to kill for.", "Hindi", "Thriller", 126, "UA", "7.9", "250,290"),
            movie("Neon Nagari", "In a near-future Bengaluru, a traffic cop discovers the city's signal grid has started making decisions of its own.", "Kannada", "Sci-Fi", 149, "UA", "8.6", "300,190"),
            movie("Chai & Monsoon", "Two rival tapri owners in Pune are forced to share one awning through a record monsoon.", "Hindi", "Romance", 118, "U", "7.6", "20,340"),
            movie("Safar 404", "Three friends on a road trip to Goa follow a GPS that keeps rerouting them into villages that should not exist.", "Hindi", "Comedy", 124, "UA", "7.8", "45,15"));
        movieRepo.saveAll(movies);

        List<Venue> cinemas = new ArrayList<>();
        cinemas.add(venueRepo.save(new Venue(pune, "Orbit Cinemas: Deccan", "Deccan Gymkhana", "CINEMA")));
        cinemas.add(venueRepo.save(new Venue(pune, "CineVerge: Baner", "Baner Road", "CINEMA")));
        cinemas.add(venueRepo.save(new Venue(mumbai, "Grand Reel: Andheri", "Andheri West", "CINEMA")));
        cinemas.add(venueRepo.save(new Venue(bengaluru, "Starline Cinemas: Indiranagar", "100 Feet Road", "CINEMA")));

        List<List<Seat>> seatsByScreen = new ArrayList<>();
        List<Screen> allScreens = new ArrayList<>();
        for (Venue cinema : cinemas) {
            for (int s = 1; s <= 2; s++) {
                Screen screen = screenRepo.save(new Screen(cinema, "Screen " + s));
                allScreens.add(screen);
                List<Seat> seats = new ArrayList<>();
                String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H", "J", "K"};
                for (int r = 0; r < rows.length; r++) {
                    String category = r < 3 ? "Classic" : (r < 7 ? "Prime" : "Recliner");
                    int price = r < 3 ? 18000 : (r < 7 ? 26000 : 42000);
                    for (int n = 1; n <= 12; n++) seats.add(new Seat(screen, rows[r], n, category, price));
                }
                seatRepo.saveAll(seats);
                seatsByScreen.add(seats);
            }
        }

        Instant now = Instant.now();
        List<Showtime> showtimes = new ArrayList<>();
        for (int m = 0; m < movies.size(); m++) {
            Movie mv = movies.get(m);
            int[] cinemaIdx = {m % cinemas.size(), (m + 2) % cinemas.size()};
            for (int ci : cinemaIdx) {
                Screen screen = allScreens.get(ci * 2 + (m % 2));
                for (int day = 0; day < 5; day++) {
                    List<Instant> times = day == 0 ? todayTimes(now) : fixedTimes(day);
                    for (Instant t : times) showtimes.add(Showtime.forMovie(mv, screen, t));
                }
            }
        }
        showtimeRepo.saveAll(showtimes);

        List<ShowSeat> showSeats = new ArrayList<>(showtimes.size() * 120);
        for (Showtime st : showtimes) {
            int screenIdx = allScreens.indexOf(st.getScreen());
            for (Seat seat : seatsByScreen.get(screenIdx)) showSeats.add(new ShowSeat(st, seat));
            if (showSeats.size() > 4000) { showSeatRepo.saveAll(showSeats); showSeats.clear(); }
        }
        if (!showSeats.isEmpty()) showSeatRepo.saveAll(showSeats);

        Venue laughLoft = venueRepo.save(new Venue(pune, "The Laugh Loft", "Koregaon Park", "EVENT"));
        Venue arena = venueRepo.save(new Venue(pune, "Balewadi Open Arena", "Balewadi", "EVENT"));
        Venue rhythm = venueRepo.save(new Venue(mumbai, "Rhythm Grounds", "Bandra West", "EVENT"));
        Venue rangbhoomi = venueRepo.save(new Venue(bengaluru, "Rangbhoomi Hall", "Malleshwaram", "EVENT"));

        seedEvent(eventRepo, showtimeRepo, tierRepo,
                new Event("Hasyaratri: Stand-up Night", "Comedy", "Raghav Menon, Sana Qureshi",
                        "Two hours of new material from two of the city's sharpest comics, plus a surprise opener.",
                        "Hindi / Marathi", 120, "340,300", pune),
                laughLoft, now, new int[]{1, 3}, 20, 0,
                new String[]{"Early Bird", "General", "VIP Sofa"},
                new int[]{49900, 69900, 149900}, new int[]{40, 120, 24});
        seedEvent(eventRepo, showtimeRepo, tierRepo,
                new Event("Neon Pulse: Electronic Night", "Music", "DJ Arka + Nova Bloom",
                        "A warehouse-sized night of melodic techno and synth-pop with a full laser rig.",
                        "Instrumental", 300, "290,320", pune),
                arena, now, new int[]{2}, 19, 30,
                new String[]{"Early Bird", "General", "Backstage"},
                new int[]{79900, 119900, 299900}, new int[]{150, 350, 40});
        seedEvent(eventRepo, showtimeRepo, tierRepo,
                new Event("Indie Echoes Fest", "Music", "Paper Boats, The Koli Project, Aaroh",
                        "Three indie acts, one open-air stage, food trucks and a vinyl market through the evening.",
                        "Hindi / English", 270, "200,150", mumbai),
                rhythm, now, new int[]{3}, 18, 0,
                new String[]{"General", "Fan Pit"},
                new int[]{99900, 199900}, new int[]{220, 50});
        seedEvent(eventRepo, showtimeRepo, tierRepo,
                new Event("Swar & Strings: Classical Fusion", "Classical", "Vid. Meera Kulkarni Ensemble",
                        "A sitar-and-cello evening moving from Yaman to original compositions.",
                        "Instrumental", 150, "45,80", bengaluru),
                rangbhoomi, now, new int[]{1}, 19, 0,
                new String[]{"Balcony", "Stalls", "Front Row"},
                new int[]{39900, 59900, 99900}, new int[]{80, 100, 30});
        seedEvent(eventRepo, showtimeRepo, tierRepo,
                new Event("Midnight Mic: Comedy Special", "Comedy", "Kabir Anand",
                        "A taping of Kabir Anand's new one-hour special. Phones are sealed at the door.",
                        "English", 90, "0,260", mumbai),
                rhythm, now, new int[]{4}, 21, 30,
                new String[]{"General", "Front Table"},
                new int[]{89900, 179900}, new int[]{140, 20});
    }

    private Movie movie(String title, String synopsis, String language, String genre, int duration,
                        String certificate, String rating, String posterTheme) {
        return new Movie(title, synopsis, language, genre, duration, certificate,
                new BigDecimal(rating), LocalDate.now(ZONE).minusDays(11), posterTheme);
    }

    private List<Instant> todayTimes(Instant now) {
        List<Instant> times = new ArrayList<>();
        for (int h : new int[]{2, 4, 6, 9}) {
            Instant t = now.plusSeconds(h * 3600L);
            long epoch = t.getEpochSecond();
            times.add(Instant.ofEpochSecond(epoch - (epoch % 900)));
        }
        return times;
    }

    private List<Instant> fixedTimes(int dayOffset) {
        LocalDate day = LocalDate.now(ZONE).plusDays(dayOffset);
        int[][] hm = {{10, 30}, {14, 0}, {18, 15}, {21, 45}};
        List<Instant> times = new ArrayList<>();
        for (int[] t : hm) times.add(LocalDateTime.of(day, LocalTime.of(t[0], t[1])).atZone(ZONE).toInstant());
        return times;
    }

    private void seedEvent(EventRepository eventRepo, ShowtimeRepository showtimeRepo, TicketTierRepository tierRepo,
                           Event event, Venue venue, Instant now, int[] dayOffsets, int hour, int minute,
                           String[] tierNames, int[] prices, int[] capacities) {
        eventRepo.save(event);
        for (int dayOffset : dayOffsets) {
            LocalDate day = LocalDate.now(ZONE).plusDays(dayOffset);
            Instant startsAt = LocalDateTime.of(day, LocalTime.of(hour, minute)).atZone(ZONE).toInstant();
            Showtime st = showtimeRepo.save(Showtime.forEvent(event, venue, startsAt));
            List<TicketTier> tiers = new ArrayList<>();
            for (int i = 0; i < tierNames.length; i++) {
                tiers.add(new TicketTier(st, tierNames[i], prices[i], capacities[i]));
            }
            tierRepo.saveAll(tiers);
        }
    }
}
