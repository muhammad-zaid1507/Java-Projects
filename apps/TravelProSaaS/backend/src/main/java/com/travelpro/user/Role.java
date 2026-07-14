package com.travelpro.user;

/**
 * Roles within an agency. Stored as a string on the user row.
 * OWNER   - full control incl. billing/subscription
 * MANAGER - manages bookings, customers, suppliers, reports
 * AGENT   - creates/edits bookings and customers
 * ACCOUNTANT - ledgers, payments, financial reports
 */
public enum Role {
    OWNER,
    MANAGER,
    AGENT,
    ACCOUNTANT
}
