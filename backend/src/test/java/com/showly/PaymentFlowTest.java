package com.showly;

import com.showly.entity.*;
import com.showly.repo.*;
import com.showly.service.BookingService;
import com.showly.service.PaymentService;
import com.showly.web.ApiException;
import com.showly.web.Dtos;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PaymentFlowTest {
    @Autowired TestFixtures fixtures;
    @Autowired BookingService bookingService;
    @Autowired PaymentService paymentService;
    @Autowired ShowSeatRepository showSeatRepo;
    @Autowired PaymentRepository paymentRepo;
    @Autowired BookingRepository bookingRepo;

    private Long firstSeatId(Showtime st) {
        return showSeatRepo.findByShowtime(st.getId()).get(0).getId();
    }

    @Test
    void holdThenPayConfirmsAndBooksSeats() {
        Showtime st = fixtures.seatedShowtime();
        Long seatId = firstSeatId(st);
        Booking b = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                "Asha", "asha@test.dev", null));
        assertEquals(18000L, b.getAmountPaise());

        Payment p = paymentService.pay(new Dtos.PaymentRequest(b.getId(), "Asha", "4242424242424242", "12/30", "123"));
        assertEquals("SUCCEEDED", p.getStatus());
        assertEquals("4242", p.getCardLast4());
        assertEquals(ShowSeat.BOOKED, showSeatRepo.findById(seatId).orElseThrow().getStatus());
        assertEquals(Booking.CONFIRMED, bookingRepo.findById(b.getId()).orElseThrow().getStatus());

        // booked seat cannot be held again
        ApiException e = assertThrows(ApiException.class, () ->
                bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                        "Ravi", "ravi@test.dev", null)));
        assertEquals(409, e.getStatus());
    }

    @Test
    void payingTwiceIsIdempotent() {
        Showtime st = fixtures.seatedShowtime();
        Long seatId = firstSeatId(st);
        Booking b = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                "Asha", "asha2@test.dev", null));
        paymentService.pay(new Dtos.PaymentRequest(b.getId(), "Asha", "4242424242424242", "12/30", "123"));
        Payment second = paymentService.pay(new Dtos.PaymentRequest(b.getId(), "Asha", "4242424242424242", "12/30", "123"));
        assertEquals("SUCCEEDED", second.getStatus());
        assertEquals(1, paymentRepo.findAll().stream().filter(p -> p.getBookingId().equals(b.getId())).count());
    }

    @Test
    void testDeclineCardIsRejected() {
        Showtime st = fixtures.seatedShowtime();
        Long seatId = firstSeatId(st);
        Booking b = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                "Asha", "asha3@test.dev", null));
        ApiException e = assertThrows(ApiException.class, () ->
                paymentService.pay(new Dtos.PaymentRequest(b.getId(), "Asha", "4000000000000002", "12/30", "123")));
        assertEquals(402, e.getStatus());
        // failed payment must not consume the hold
        assertEquals(Booking.PENDING, bookingRepo.findById(b.getId()).orElseThrow().getStatus());
        assertEquals(ShowSeat.HELD, showSeatRepo.findById(seatId).orElseThrow().getStatus());
    }

    @Test
    void amountReflectsMixedCategories() {
        Showtime st = fixtures.seatedShowtime();
        List<ShowSeat> seats = showSeatRepo.findByShowtime(st.getId());
        Long classic = seats.stream().filter(s -> s.getSeat().getCategory().equals("Classic")).findFirst().orElseThrow().getId();
        Long prime = seats.stream().filter(s -> s.getSeat().getCategory().equals("Prime")).findFirst().orElseThrow().getId();
        Booking b = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(classic, prime), null,
                "Asha", "asha4@test.dev", null));
        assertEquals(18000L + 26000L, b.getAmountPaise());
    }
}
