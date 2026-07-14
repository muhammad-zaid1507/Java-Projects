package com.travelpro.payment.dto;

import com.travelpro.payment.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        String direction,
        String accountType,
        Long accountId,
        LocalDate paymentDate,
        String method,
        String currency,
        BigDecimal exchangeRate,
        BigDecimal amount,
        BigDecimal amountBase,
        String reference,
        String notes,
        Instant createdAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getDirection().name(), p.getAccountType().name(), p.getAccountId(),
                p.getPaymentDate(), p.getMethod().name(), p.getCurrency(), p.getExchangeRate(),
                p.getAmount(), p.getAmountBase(), p.getReference(), p.getNotes(), p.getCreatedAt());
    }
}
