package com.showly.service;

import com.showly.entity.*;
import com.showly.repo.*;
import com.showly.web.ApiException;
import com.showly.web.Dtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * TestPay is a simulated payment provider for this portfolio demo.
 * Card 4242 4242 4242 4242 always succeeds; a card ending in 0002 is declined.
 * No real charge is ever made. Payment is idempotent per booking:
 * paying an already-CONFIRMED booking returns the existing payment.
 */
@Service
public class PaymentService {
    public static final String PROVIDER = "TestPay";

    private final BookingRepository bookingRepo;
    private final ShowSeatRepository showSeatRepo;
    private final PaymentRepository paymentRepo;
    private final BookingTierRepository bookingTierRepo;
    private final TicketTierRepository tierRepo;
    private final BookingSeatRepository bookingSeatRepo;

    public PaymentService(BookingRepository bookingRepo, ShowSeatRepository showSeatRepo,
                          PaymentRepository paymentRepo, BookingTierRepository bookingTierRepo,
                          TicketTierRepository tierRepo, BookingSeatRepository bookingSeatRepo) {
        this.bookingRepo = bookingRepo; this.showSeatRepo = showSeatRepo; this.paymentRepo = paymentRepo;
        this.bookingTierRepo = bookingTierRepo; this.tierRepo = tierRepo; this.bookingSeatRepo = bookingSeatRepo;
    }

    @Transactional
    public Payment pay(Dtos.PaymentRequest req) {
        Booking booking = bookingRepo.lockById(req.bookingId())
                .orElseThrow(() -> new ApiException(404, "Booking not found"));

        if (Booking.CONFIRMED.equals(booking.getStatus())) {
            return paymentRepo.findByBookingId(booking.getId())
                    .orElseThrow(() -> new ApiException(500, "Payment record missing for confirmed booking"));
        }
        if (!Booking.PENDING.equals(booking.getStatus())) {
            throw new ApiException(409, "Booking is " + booking.getStatus().toLowerCase() + " and cannot be paid");
        }
        if (booking.getExpiresAt().isBefore(Instant.now())) {
            booking.expire();
            bookingSeatRepo.deleteByBookingId(booking.getId());
            showSeatRepo.releaseByBooking(booking.getId());
            for (BookingTier line : bookingTierRepo.findByBookingId(booking.getId())) {
                tierRepo.lockById(line.getTierId()).ifPresent(t -> t.addSold(-line.getQty()));
            }
            throw new ApiException(410, "Your hold expired and the seats were released. Please book again.");
        }

        String digits = req.cardNumber().replaceAll("[^0-9]", "");
        if (digits.length() < 12 || digits.length() > 19) {
            throw new ApiException(402, "Card declined: invalid card number");
        }
        if (digits.endsWith("0002")) {
            throw new ApiException(402, "Card declined by TestPay (test decline card)");
        }

        Payment payment = new Payment(booking.getId(), PROVIDER, booking.getAmountPaise(), "SUCCEEDED",
                digits.substring(digits.length() - 4));
        payment = paymentRepo.save(payment);

        List<ShowSeat> seats = showSeatRepo.findByBookingId(booking.getId());
        for (ShowSeat ss : seats) ss.book();
        booking.confirm();
        return payment;
    }
}
