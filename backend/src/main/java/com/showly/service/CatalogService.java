package com.showly.service;

import com.showly.entity.*;
import com.showly.repo.*;
import com.showly.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    private final CityRepository cityRepo;
    private final MovieRepository movieRepo;
    private final EventRepository eventRepo;
    private final ShowtimeRepository showtimeRepo;
    private final ShowSeatRepository showSeatRepo;
    private final TicketTierRepository tierRepo;
    private final BookingRepository bookingRepo;
    private final BookingSeatRepository bookingSeatRepo;
    private final BookingTierRepository bookingTierRepo;
    private final PaymentRepository paymentRepo;
    private final BookingService bookingService;

    public CatalogService(CityRepository cityRepo, MovieRepository movieRepo, EventRepository eventRepo,
                          ShowtimeRepository showtimeRepo, ShowSeatRepository showSeatRepo,
                          TicketTierRepository tierRepo, BookingRepository bookingRepo,
                          BookingSeatRepository bookingSeatRepo, BookingTierRepository bookingTierRepo,
                          PaymentRepository paymentRepo, BookingService bookingService) {
        this.cityRepo = cityRepo; this.movieRepo = movieRepo; this.eventRepo = eventRepo;
        this.showtimeRepo = showtimeRepo; this.showSeatRepo = showSeatRepo; this.tierRepo = tierRepo;
        this.bookingRepo = bookingRepo; this.bookingSeatRepo = bookingSeatRepo;
        this.bookingTierRepo = bookingTierRepo; this.paymentRepo = paymentRepo;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public List<City> cities() { return cityRepo.findAll(); }

    @Transactional(readOnly = true)
    public List<Movie> moviesInCity(Long cityId) {
        List<Long> ids = showtimeRepo.findMovieIdsInCity(cityId, Instant.now());
        return ids.isEmpty() ? List.of() : movieRepo.findAllById(ids);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> eventsInCity(Long cityId) {
        List<Long> ids = showtimeRepo.findEventIdsInCity(cityId, Instant.now());
        List<Map<String, Object>> out = new ArrayList<>();
        for (Event e : eventRepo.findAllById(ids)) {
            Map<String, Object> em = new LinkedHashMap<>();
            em.put("id", e.getId());
            em.put("title", e.getTitle());
            em.put("category", e.getCategory());
            em.put("artist", e.getArtist());
            em.put("synopsis", e.getSynopsis());
            em.put("language", e.getLanguage());
            em.put("durationMin", e.getDurationMin());
            em.put("posterTheme", e.getPosterTheme());
            out.add(em);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> movieDetail(Long movieId, Long cityId) {
        Movie movie = movieRepo.findById(movieId).orElseThrow(() -> new ApiException(404, "Movie not found"));
        Instant from = Instant.now();
        Instant to = from.plusSeconds(7L * 24 * 3600);
        List<Showtime> showtimes = cityId != null
                ? showtimeRepo.findMovieShowtimes(movieId, cityId, from, to)
                : showtimeRepo.findAll().stream().filter(s -> s.getMovie() != null && s.getMovie().getId().equals(movieId)).toList();
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        Map<LocalDate, Map<Venue, List<Showtime>>> grouped = new TreeMap<>();
        for (Showtime s : showtimes) {
            LocalDate d = s.getStartsAt().atZone(zone).toLocalDate();
            grouped.computeIfAbsent(d, k -> new LinkedHashMap<>())
                    .computeIfAbsent(s.getVenue(), k -> new ArrayList<>()).add(s);
        }
        List<Map<String, Object>> dates = new ArrayList<>();
        for (var day : grouped.entrySet()) {
            List<Map<String, Object>> venues = new ArrayList<>();
            for (var v : day.getValue().entrySet()) {
                List<Map<String, Object>> shows = new ArrayList<>();
                int minPrice = Integer.MAX_VALUE;
                for (Showtime s : v.getValue()) {
                    List<ShowSeat> seats = showSeatRepo.findByShowtime(s.getId());
                    long available = seats.stream().filter(ss -> ss.isEffectivelyAvailable(Instant.now())).count();
                    int showMin = seats.stream().mapToInt(ss -> ss.getSeat().getPricePaise()).min().orElse(0);
                    minPrice = Math.min(minPrice, showMin);
                    Map<String, Object> sm = new LinkedHashMap<>();
                    sm.put("showtimeId", s.getId());
                    sm.put("startsAt", s.getStartsAt().toString());
                    sm.put("screenName", s.getScreen().getName());
                    sm.put("availableSeats", available);
                    sm.put("minPricePaise", showMin);
                    shows.add(sm);
                }
                Map<String, Object> vm = new LinkedHashMap<>();
                vm.put("venueId", v.getKey().getId());
                vm.put("venueName", v.getKey().getName());
                vm.put("area", v.getKey().getArea());
                vm.put("minPricePaise", minPrice == Integer.MAX_VALUE ? 0 : minPrice);
                vm.put("shows", shows);
                venues.add(vm);
            }
            Map<String, Object> dm = new LinkedHashMap<>();
            dm.put("date", day.getKey().toString());
            dm.put("venues", venues);
            dates.add(dm);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("movie", movie);
        result.put("dates", dates);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> eventDetail(Long eventId) {
        Event event = eventRepo.findById(eventId).orElseThrow(() -> new ApiException(404, "Event not found"));
        List<Showtime> showtimes = showtimeRepo.findEventShowtimes(eventId, Instant.now());
        List<Map<String, Object>> shows = new ArrayList<>();
        for (Showtime s : showtimes) {
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("showtimeId", s.getId());
            sm.put("startsAt", s.getStartsAt().toString());
            sm.put("venueName", s.getVenue().getName());
            sm.put("area", s.getVenue().getArea());
            sm.put("seatingType", s.getSeatingType());
            List<Map<String, Object>> tiers = new ArrayList<>();
            for (TicketTier t : tierRepo.findByShowtimeIdOrderByPricePaise(s.getId())) {
                Map<String, Object> tm = new LinkedHashMap<>();
                tm.put("tierId", t.getId());
                tm.put("name", t.getName());
                tm.put("pricePaise", t.getPricePaise());
                tm.put("remaining", t.remaining());
                tiers.add(tm);
            }
            sm.put("tiers", tiers);
            shows.add(sm);
        }
        Map<String, Object> em = new LinkedHashMap<>();
        em.put("id", event.getId());
        em.put("title", event.getTitle());
        em.put("category", event.getCategory());
        em.put("artist", event.getArtist());
        em.put("synopsis", event.getSynopsis());
        em.put("language", event.getLanguage());
        em.put("durationMin", event.getDurationMin());
        em.put("posterTheme", event.getPosterTheme());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("event", em);
        result.put("shows", shows);
        return result;
    }

    @Transactional
    public Map<String, Object> seatMap(Long showtimeId) {
        bookingService.releaseExpired();
        Showtime showtime = showtimeRepo.findById(showtimeId).orElseThrow(() -> new ApiException(404, "Show not found"));
        List<ShowSeat> seats = showSeatRepo.findByShowtime(showtimeId);
        Map<String, List<Map<String, Object>>> rows = new LinkedHashMap<>();
        for (ShowSeat ss : seats) {
            Seat seat = ss.getSeat();
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("showSeatId", ss.getId());
            sm.put("seatNo", seat.getSeatNo());
            sm.put("category", seat.getCategory());
            sm.put("pricePaise", seat.getPricePaise());
            sm.put("status", ss.getStatus());
            rows.computeIfAbsent(seat.getRowLabel(), k -> new ArrayList<>()).add(sm);
        }
        List<Map<String, Object>> rowList = new ArrayList<>();
        rows.forEach((label, list) -> {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("row", label);
            rm.put("category", list.get(0).get("category"));
            rm.put("pricePaise", list.get(0).get("pricePaise"));
            rm.put("seats", list);
            rowList.add(rm);
        });
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("showtimeId", showtime.getId());
        result.put("startsAt", showtime.getStartsAt().toString());
        result.put("title", showtime.getMovie() != null ? showtime.getMovie().getTitle() : showtime.getEvent().getTitle());
        result.put("venueName", showtime.getVenue().getName());
        result.put("screenName", showtime.getScreen() != null ? showtime.getScreen().getName() : null);
        result.put("rows", rowList);
        return result;
    }

    @Transactional(readOnly = true)
    public Booking bookingById(Long id) {
        return bookingRepo.findById(id).orElseThrow(() -> new ApiException(404, "Booking not found"));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> bookingView(String code) {
        Booking b = bookingRepo.findByCode(code).orElseThrow(() -> new ApiException(404, "Booking not found"));
        return bookingView(b);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> bookingsByEmail(String email) {
        return bookingRepo.findByEmailOrderByCreatedAtDesc(email.trim().toLowerCase())
                .stream().map(this::bookingView).collect(Collectors.toList());
    }

    private Map<String, Object> bookingView(Booking b) {
        Showtime s = b.getShowtime();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", b.getCode());
        m.put("status", b.getStatus());
        m.put("amountPaise", b.getAmountPaise());
        m.put("customerName", b.getCustomerName());
        m.put("email", b.getEmail());
        m.put("createdAt", b.getCreatedAt().toString());
        m.put("expiresAt", b.getExpiresAt().toString());
        m.put("confirmedAt", b.getConfirmedAt() != null ? b.getConfirmedAt().toString() : null);
        m.put("title", s.getMovie() != null ? s.getMovie().getTitle() : s.getEvent().getTitle());
        m.put("kind", s.getMovie() != null ? "MOVIE" : "EVENT");
        m.put("posterTheme", s.getMovie() != null ? s.getMovie().getPosterTheme() : s.getEvent().getPosterTheme());
        m.put("startsAt", s.getStartsAt().toString());
        m.put("venueName", s.getVenue().getName());
        m.put("area", s.getVenue().getArea());
        m.put("screenName", s.getScreen() != null ? s.getScreen().getName() : null);
        List<String> seatLabels = new ArrayList<>();
        for (BookingSeat bs : bookingSeatRepo.findByIdBookingId(b.getId())) {
            ShowSeat ss = showSeatRepo.findById(bs.getShowSeatId()).orElse(null);
            if (ss != null) seatLabels.add(ss.getSeat().getRowLabel() + ss.getSeat().getSeatNo());
        }
        Collections.sort(seatLabels);
        m.put("seats", seatLabels);
        List<Map<String, Object>> tierLines = new ArrayList<>();
        for (BookingTier bt : bookingTierRepo.findByBookingId(b.getId())) {
            TicketTier t = tierRepo.findById(bt.getTierId()).orElse(null);
            Map<String, Object> tm = new LinkedHashMap<>();
            tm.put("name", t != null ? t.getName() : "Tier");
            tm.put("qty", bt.getQty());
            tm.put("unitPricePaise", bt.getUnitPricePaise());
            tierLines.add(tm);
        }
        m.put("tiers", tierLines);
        paymentRepo.findByBookingId(b.getId()).ifPresent(p -> {
            m.put("paymentProvider", p.getProvider());
            m.put("cardLast4", p.getCardLast4());
        });
        return m;
    }
}
