package com.showly.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record TierQty(@NotNull Long tierId, @NotNull Integer qty) {}

    public record HoldRequest(
            @NotNull Long showtimeId,
            List<Long> showSeatIds,
            List<TierQty> tiers,
            @NotBlank String name,
            @NotBlank @Email String email,
            String phone) {}

    public record PaymentRequest(
            @NotNull Long bookingId,
            @NotBlank String cardName,
            @NotBlank String cardNumber,
            @NotBlank String expiry,
            @NotBlank String cvv) {}

    public record HoldResponse(Long bookingId, String code, Long amountPaise, Instant expiresAt) {}
    public record PaymentResponse(String status, String bookingCode, String cardLast4) {}
}
