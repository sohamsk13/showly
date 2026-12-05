package com.showly.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class HoldExpiryJob {
    private final BookingService bookingService;

    public HoldExpiryJob(BookingService bookingService) { this.bookingService = bookingService; }

    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void sweep() {
        bookingService.releaseExpired();
    }
}
