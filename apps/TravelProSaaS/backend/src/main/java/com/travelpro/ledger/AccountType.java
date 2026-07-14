package com.travelpro.ledger;

/** Which kind of party a ledger entry / payment belongs to. */
public enum AccountType {
    CUSTOMER,   // receivable: positive balance = customer owes the agency
    SUPPLIER    // payable:    positive balance = agency owes the supplier
}
