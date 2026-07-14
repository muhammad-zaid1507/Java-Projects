package com.travelpro.ledger.dto;

import java.math.BigDecimal;

/** Closing balance for one party, for the balances overview list. */
public record AccountBalanceResponse(
        String accountType,
        Long accountId,
        String accountName,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        BigDecimal balance
) {
}
