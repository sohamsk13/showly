package com.showly.web;

import com.showly.entity.Booking;
import com.showly.entity.Payment;
import com.showly.service.BookingService;
import com.showly.service.CatalogService;
import com.showly.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final CatalogService catalog;

    public BookingController(BookingService bookingService, PaymentService paymentService, CatalogService catalog) {
        this.bookingService = bookingService; this.paymentService = paymentService; this.catalog = catalog;
    }

    @PostMapping("/holds")
    public Dtos.HoldResponse hold(@Valid @RequestBody Dtos.HoldRequest req) {
        Booking b = bookingService.createHold(req);
        return new Dtos.HoldResponse(b.getId(), b.getCode(), b.getAmountPaise(), b.getExpiresAt());
    }

    @PostMapping("/payments")
    public Dtos.PaymentResponse pay(@Valid @RequestBody Dtos.PaymentRequest req) {
        Payment p = paymentService.pay(req);
        Booking b = catalog.bookingById(p.getBookingId());
        return new Dtos.PaymentResponse(p.getStatus(), b.getCode(), p.getCardLast4());
    }

    @GetMapping("/bookings/{code}")
    public Map<String, Object> booking(@PathVariable String code) { return catalog.bookingView(code); }

    @GetMapping("/bookings")
    public List<Map<String, Object>> bookings(@RequestParam String email) {
        return catalog.bookingsByEmail(email);
    }
}
