package com.travelpro.payment.dto;

import com.travelpro.payment.PaymentDirection;
import com.travelpro.payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Records a receipt or payment. For a RECEIPT, {@code accountId} is a customer id;
 * for a PAYMENT, it is a supplier id.
 */
public record PaymentRequest(
        @NotNull PaymentDirection direction,
        @NotNull Long accountId,
        LocalDate paymentDate,          // defaults to today
        PaymentMethod method,           // defaults to CASH
        String currency,                // defaults to agency base currency
        @PositiveOrZero BigDecimal exchangeRate,   // defaults to 1
        @NotNull @Positive BigDecimal amount,
        String reference,
        String notes
) {
}
