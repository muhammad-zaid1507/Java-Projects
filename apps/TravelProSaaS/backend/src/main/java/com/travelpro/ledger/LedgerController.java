package com.travelpro.ledger;

import com.travelpro.ledger.dto.AccountBalanceResponse;
import com.travelpro.ledger.dto.LedgerStatementResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Financial data - restricted to roles that handle money. */
@RestController
@RequestMapping("/api/ledger")
@PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'ACCOUNTANT')")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    /** Full statement (with running balance) for one customer. */
    @GetMapping("/customer/{customerId}")
    public LedgerStatementResponse customerStatement(@PathVariable Long customerId) {
        return ledgerService.statement(AccountType.CUSTOMER, customerId);
    }

    /** Full statement (with running balance) for one supplier. */
    @GetMapping("/supplier/{supplierId}")
    public LedgerStatementResponse supplierStatement(@PathVariable Long supplierId) {
        return ledgerService.statement(AccountType.SUPPLIER, supplierId);
    }

    /** Closing balances for all customers with activity (receivables). */
    @GetMapping("/balances/customers")
    public List<AccountBalanceResponse> customerBalances() {
        return ledgerService.balances(AccountType.CUSTOMER);
    }

    /** Closing balances for all suppliers with activity (payables). */
    @GetMapping("/balances/suppliers")
    public List<AccountBalanceResponse> supplierBalances() {
        return ledgerService.balances(AccountType.SUPPLIER);
    }
}
