package com.travelpro.ledger;

import com.travelpro.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Turns business events (bookings, payments) into ledger entries. Kept decoupled from the
 * booking/payment entities (plain parameters) so those modules depend on the ledger, not
 * the other way around.
 */
@Service
public class LedgerPostingService {

    private final LedgerEntryRepository ledgerRepository;

    public LedgerPostingService(LedgerEntryRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
    }

    /**
     * (Re)posts the ledger entries for a booking: removes any it created before, then, if
     * the booking is live (CONFIRMED/COMPLETED), posts a customer sale debit and, when a
     * supplier is set, a supplier purchase credit. Idempotent — safe to call on every save.
     */
    @Transactional
    public void postBooking(Long bookingId, String reference, LocalDate date,
                            Long customerId, BigDecimal saleBase,
                            Long supplierId, BigDecimal costBase, boolean live) {
        Long tenantId = TenantContext.requireTenantId();
        ledgerRepository.deleteBySource(tenantId, LedgerSourceType.BOOKING, bookingId);
        if (!live) {
            return;
        }
        if (isPositive(saleBase)) {
            // Customer owes us the sale price → debit the customer.
            save(AccountType.CUSTOMER, customerId, date, "Sale - " + reference,
                    saleBase, BigDecimal.ZERO, LedgerSourceType.BOOKING, bookingId);
        }
        if (supplierId != null && isPositive(costBase)) {
            // We owe the supplier the cost → credit the supplier.
            save(AccountType.SUPPLIER, supplierId, date, "Purchase - " + reference,
                    BigDecimal.ZERO, costBase, LedgerSourceType.BOOKING, bookingId);
        }
    }

    /** Removes the ledger entries created by a booking (e.g. on hard delete). */
    @Transactional
    public void removeBookingEntries(Long bookingId) {
        ledgerRepository.deleteBySource(TenantContext.requireTenantId(),
                LedgerSourceType.BOOKING, bookingId);
    }

    /**
     * Posts the single ledger entry for a payment.
     * RECEIPT from a customer → credit the customer (reduces receivable).
     * PAYMENT to a supplier   → debit the supplier (reduces payable).
     */
    @Transactional
    public void postPayment(Long paymentId, AccountType accountType, Long accountId,
                            LocalDate date, BigDecimal amountBase, String description) {
        removePaymentEntries(paymentId);
        if (accountType == AccountType.CUSTOMER) {
            save(AccountType.CUSTOMER, accountId, date, description,
                    BigDecimal.ZERO, amountBase, LedgerSourceType.PAYMENT, paymentId);
        } else {
            save(AccountType.SUPPLIER, accountId, date, description,
                    amountBase, BigDecimal.ZERO, LedgerSourceType.PAYMENT, paymentId);
        }
    }

    @Transactional
    public void removePaymentEntries(Long paymentId) {
        ledgerRepository.deleteBySource(TenantContext.requireTenantId(),
                LedgerSourceType.PAYMENT, paymentId);
    }

    private void save(AccountType type, Long accountId, LocalDate date, String description,
                      BigDecimal debit, BigDecimal credit, LedgerSourceType sourceType, Long sourceId) {
        LedgerEntry e = new LedgerEntry();
        e.setAccountType(type);
        e.setAccountId(accountId);
        e.setEntryDate(date);
        e.setDescription(description);
        e.setDebit(debit);
        e.setCredit(credit);
        e.setSourceType(sourceType);
        e.setSourceId(sourceId);
        ledgerRepository.save(e);
    }

    private boolean isPositive(BigDecimal v) {
        return v != null && v.compareTo(BigDecimal.ZERO) > 0;
    }
}
