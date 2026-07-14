package com.travelpro.ledger;

/** What generated a ledger entry, so it can be traced back (and re-posted). */
public enum LedgerSourceType {
    BOOKING,    // sale (customer debit) or purchase (supplier credit) from a booking
    PAYMENT,    // a receipt from a customer or a payment to a supplier
    OPENING,    // opening balance when onboarding a party
    MANUAL      // manual adjustment
}
