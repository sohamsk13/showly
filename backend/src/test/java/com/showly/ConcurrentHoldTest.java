package com.showly;

import com.showly.entity.*;
import com.showly.repo.*;
import com.showly.service.BookingService;
import com.showly.web.ApiException;
import com.showly.web.Dtos;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ConcurrentHoldTest {
    @Autowired TestFixtures fixtures;
    @Autowired BookingService bookingService;
    @Autowired ShowSeatRepository showSeatRepo;
    @Autowired TicketTierRepository tierRepo;

    @Test
    void twentyThreadsCompeteForOneSeat_exactlyOneWins() throws Exception {
        Showtime st = fixtures.seatedShowtime();
        Long seatShowId = showSeatRepo.findByShowtime(st.getId()).get(0).getId();

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();
        try {
            List<Future<?>> futures = new CopyOnWriteArrayList<>();
            for (int i = 0; i < threads; i++) {
                final int n = i;
                futures.add(pool.submit(() -> {
                    try {
                        start.await();
                        bookingService.createHold(new Dtos.HoldRequest(st.getId(), List.of(seatShowId), null,
                                "User " + n, "user" + n + "@test.dev", null));
                        success.incrementAndGet();
                    } catch (ApiException e) {
                        if (e.getStatus() == 409) conflict.incrementAndGet();
                        else throw new RuntimeException(e);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }));
            }
            start.countDown();
            for (Future<?> f : futures) f.get(30, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, success.get(), "exactly one hold must win the seat");
        assertEquals(threads - 1, conflict.get(), "every loser must get a 409 conflict");
        ShowSeat ss = showSeatRepo.findById(seatShowId).orElseThrow();
        assertEquals(ShowSeat.HELD, ss.getStatus());
    }

    @Test
    void gaTierNeverOversellsUnderConcurrency() throws Exception {
        TicketTier tier = fixtures.gaTier(5);
        Long showtimeId = tier.getShowtime().getId();
        Long tierId = tier.getId();

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();
        try {
            List<Future<?>> futures = new CopyOnWriteArrayList<>();
            for (int i = 0; i < threads; i++) {
                final int n = i;
                futures.add(pool.submit(() -> {
                    try {
                        start.await();
                        bookingService.createHold(new Dtos.HoldRequest(showtimeId, null,
                                List.of(new Dtos.TierQty(tierId, 1)), "User " + n, "ga" + n + "@test.dev", null));
                        success.incrementAndGet();
                    } catch (ApiException e) {
                        if (e.getStatus() == 409) conflict.incrementAndGet();
                        else throw new RuntimeException(e);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }));
            }
            start.countDown();
            for (Future<?> f : futures) f.get(30, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        assertEquals(5, success.get());
        assertEquals(15, conflict.get());
        assertEquals(5, tierRepo.findById(tierId).orElseThrow().getSold());
    }
}
