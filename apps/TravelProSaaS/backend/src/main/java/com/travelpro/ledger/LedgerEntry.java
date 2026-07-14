package com.travelpro.ledger;

import com.travelpro.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One line in a party's ledger, always in the agency base currency. Amounts are split
 * into debit and credit columns (classic ledger). What a balance means depends on the
 * account type:
 * <ul>
 *   <li>CUSTOMER (receivable): balance = debit − credit; positive = customer owes us.</li>
 *   <li>SUPPLIER (payable): balance = credit − debit; positive = we owe the supplier.</li>
 * </ul>
 * Entries are never edited in place; corrections are new entries. Entries sourced from a
 * booking are re-posted (deleted + recreated) when that booking changes.
 */
@Entity
@Table(name = "ledger_entry")
@Getter
@Setter
public class LedgerEntry extends TenantAwareEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    /** customer id or supplier id, depending on accountType. */
    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal debit = BigDecimal.ZERO;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal credit = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private LedgerSourceType sourceType;

    @Column(name = "source_id")
    private Long sourceId;
}
