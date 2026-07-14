package com.travelpro.ledger;

import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.customer.CustomerRepository;
import com.travelpro.ledger.dto.AccountBalanceResponse;
import com.travelpro.ledger.dto.LedgerLineResponse;
import com.travelpro.ledger.dto.LedgerStatementResponse;
import com.travelpro.supplier.SupplierRepository;
import com.travelpro.tenant.TenantContext;
import com.travelpro.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class LedgerService {

    private final LedgerEntryRepository ledgerRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final TenantRepository tenantRepository;

    public LedgerService(LedgerEntryRepository ledgerRepository,
                         CustomerRepository customerRepository,
                         SupplierRepository supplierRepository,
                         TenantRepository tenantRepository) {
        this.ledgerRepository = ledgerRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public LedgerStatementResponse statement(AccountType accountType, Long accountId) {
        Long tenantId = TenantContext.requireTenantId();
        String name = accountName(accountType, accountId, tenantId);

        List<LedgerEntry> entries = ledgerRepository
                .findByTenantIdAndAccountTypeAndAccountIdOrderByEntryDateAscIdAsc(
                        tenantId, accountType, accountId);

        List<LedgerLineResponse> lines = new ArrayList<>();
        BigDecimal running = BigDecimal.ZERO;
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (LedgerEntry e : entries) {
            running = running.add(signed(accountType, e.getDebit(), e.getCredit()));
            totalDebit = totalDebit.add(e.getDebit());
            totalCredit = totalCredit.add(e.getCredit());
            lines.add(new LedgerLineResponse(
                    e.getId(), e.getEntryDate(), e.getDescription(),
                    e.getDebit(), e.getCredit(), running,
                    e.getSourceType().name(), e.getSourceId()));
        }

        return new LedgerStatementResponse(
                accountType.name(), accountId, name, baseCurrency(tenantId),
                totalDebit, totalCredit, running, lines);
    }

    @Transactional(readOnly = true)
    public List<AccountBalanceResponse> balances(AccountType accountType) {
        Long tenantId = TenantContext.requireTenantId();
        List<AccountBalanceResponse> result = new ArrayList<>();
        for (AccountBalanceView v : ledgerRepository.balancesByAccount(tenantId, accountType)) {
            BigDecimal balance = signed(accountType, v.getTotalDebit(), v.getTotalCredit());
            result.add(new AccountBalanceResponse(
                    accountType.name(), v.getAccountId(),
                    accountName(accountType, v.getAccountId(), tenantId),
                    v.getTotalDebit(), v.getTotalCredit(), balance));
        }
        // Biggest outstanding balances first.
        result.sort(Comparator.comparing(AccountBalanceResponse::balance).reversed());
        return result;
    }

    /** Balance sign per account type: receivable for customers, payable for suppliers. */
    private BigDecimal signed(AccountType type, BigDecimal debit, BigDecimal credit) {
        BigDecimal d = debit != null ? debit : BigDecimal.ZERO;
        BigDecimal c = credit != null ? credit : BigDecimal.ZERO;
        return type == AccountType.CUSTOMER ? d.subtract(c) : c.subtract(d);
    }

    private String accountName(AccountType type, Long accountId, Long tenantId) {
        if (type == AccountType.CUSTOMER) {
            return customerRepository.findByIdAndTenantId(accountId, tenantId)
                    .map(c -> c.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + accountId));
        }
        return supplierRepository.findByIdAndTenantId(accountId, tenantId)
                .map(s -> s.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + accountId));
    }

    private String baseCurrency(Long tenantId) {
        return tenantRepository.findById(tenantId)
                .map(t -> t.getBaseCurrency())
                .orElse("USD");
    }
}
