package com.travelpro.payment;

import com.travelpro.common.TenantAwareEntity;
import com.travelpro.ledger.AccountType;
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
 * A recorded receipt (from a customer) or payment (to a supplier). Creating one posts a
 * matching ledger entry that moves the party's balance.
 */
@Entity
@Table(name = "payment")
@Getter
@Setter
public class Payment extends TenantAwareEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentDirection direction;

    /** The counterparty kind: CUSTOMER for a receipt, SUPPLIER for a payment. */
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate = LocalDate.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method = PaymentMethod.CASH;

    // ----- money -----
    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "amount_base", nullable = false, precision = 18, scale = 2)
    private BigDecimal amountBase = BigDecimal.ZERO;

    /** External reference: cheque number, bank txn id, etc. */
    private String reference;

    @Column(length = 1000)
    private String notes;
}
