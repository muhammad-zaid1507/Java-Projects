package com.travelpro.ledger;

import java.math.BigDecimal;

/** Aggregated debit/credit totals for one account, used to compute balances. */
public interface AccountBalanceView {
    Long getAccountId();
    BigDecimal getTotalDebit();
    BigDecimal getTotalCredit();
}
