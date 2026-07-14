package com.travelpro.ledger.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One statement line with the running balance after it. */
public record LedgerLineResponse(
        Long id,
        LocalDate entryDate,
        String description,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal balance,
        String sourceType,
        Long sourceId
) {
}
