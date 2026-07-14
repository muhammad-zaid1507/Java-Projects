package com.travelpro.ledger.dto;

import java.math.BigDecimal;
import java.util.List;

/** A party's full ledger statement plus totals and closing balance (in base currency). */
public record LedgerStatementResponse(
        String accountType,
        Long accountId,
        String accountName,
        String baseCurrency,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        BigDecimal balance,
        List<LedgerLineResponse> lines
) {
}
