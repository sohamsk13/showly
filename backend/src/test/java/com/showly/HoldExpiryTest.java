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

@SpringBootTest(properties = "showly.hold-ttl-seconds=1")
@ActiveProfiles("test")
class HoldExpiryTest {
    @Autowired TestFixtures fixtures;
    @Autowired BookingService bookingService;
    @Autowired PaymentService paymentService;
    @Autowired ShowSeatRepository showSeatRepo;
    @Autowired BookingRepository bookingRepo;

    @Test
    void expiredHoldReleasesSeatAndRejectsPayment() throws Exception {
        Showtime st = fixtures.seatedShowtime();
        Long seatId = showSeatRepo.findByShowtime(st.getId()).get(0).getId();
        Booking b = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                "Asha", "asha5@test.dev", null));
        assertEquals(ShowSeat.HELD, showSeatRepo.findById(seatId).orElseThrow().getStatus());

        Thread.sleep(1200);
        assertEquals(1, bookingService.releaseExpired());

        assertEquals(Booking.EXPIRED, bookingRepo.findById(b.getId()).orElseThrow().getStatus());
        assertEquals(ShowSeat.AVAILABLE, showSeatRepo.findById(seatId).orElseThrow().getStatus());

        ApiException e = assertThrows(ApiException.class, () ->
                paymentService.pay(new Dtos.PaymentRequest(b.getId(), "Asha", "4242424242424242", "12/30", "123")));
        assertEquals(409, e.getStatus()); // booking already EXPIRED, not payable

        // someone else can now take the seat
        Booking b2 = bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatId), null,
                "Ravi", "ravi5@test.dev", null));
        assertEquals(Booking.PENDING, b2.getStatus());
    }
}
