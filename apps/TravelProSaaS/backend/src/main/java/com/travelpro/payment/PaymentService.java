package com.travelpro.payment;

import com.travelpro.common.exception.BadRequestException;
import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.customer.CustomerRepository;
import com.travelpro.ledger.AccountType;
import com.travelpro.ledger.LedgerPostingService;
import com.travelpro.payment.dto.PaymentRequest;
import com.travelpro.payment.dto.PaymentResponse;
import com.travelpro.supplier.SupplierRepository;
import com.travelpro.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final LedgerPostingService ledgerPostingService;

    public PaymentService(PaymentRepository paymentRepository,
                          CustomerRepository customerRepository,
                          SupplierRepository supplierRepository,
                          LedgerPostingService ledgerPostingService) {
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.ledgerPostingService = ledgerPostingService;
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> list(PaymentDirection direction, AccountType accountType,
                                      Long accountId, LocalDate from, LocalDate to, Pageable pageable) {
        return paymentRepository.search(TenantContext.requireTenantId(), direction, accountType,
                        accountId, from, to, pageable)
                .map(PaymentResponse::from);
    }

    @Transactional(readOnly = true)
    public PaymentResponse get(Long id) {
        return PaymentResponse.from(loadOwned(id));
    }

    @Transactional
    public PaymentResponse create(PaymentRequest req) {
        Long tenantId = TenantContext.requireTenantId();
        AccountType accountType = req.direction() == PaymentDirection.RECEIPT
                ? AccountType.CUSTOMER : AccountType.SUPPLIER;

        // The counterparty must belong to this agency.
        if (accountType == AccountType.CUSTOMER) {
            customerRepository.findByIdAndTenantId(req.accountId(), tenantId)
                    .orElseThrow(() -> new BadRequestException("Customer not found: " + req.accountId()));
        } else {
            supplierRepository.findByIdAndTenantId(req.accountId(), tenantId)
                    .orElseThrow(() -> new BadRequestException("Supplier not found: " + req.accountId()));
        }

        Payment p = new Payment();
        p.setDirection(req.direction());
        p.setAccountType(accountType);
        p.setAccountId(req.accountId());
        p.setPaymentDate(req.paymentDate() != null ? req.paymentDate() : LocalDate.now());
        p.setMethod(req.method() != null ? req.method() : PaymentMethod.CASH);
        p.setCurrency(req.currency() != null && !req.currency().isBlank()
                ? req.currency().trim().toUpperCase() : "USD");
        p.setExchangeRate(req.exchangeRate() != null ? req.exchangeRate() : BigDecimal.ONE);
        p.setAmount(req.amount());
        p.setAmountBase(req.amount().multiply(p.getExchangeRate()).setScale(2, RoundingMode.HALF_UP));
        p.setReference(req.reference());
        p.setNotes(req.notes());

        Payment saved = paymentRepository.save(p);

        String desc = (req.direction() == PaymentDirection.RECEIPT ? "Receipt" : "Payment")
                + " - " + saved.getMethod().name()
                + (saved.getReference() != null && !saved.getReference().isBlank()
                    ? " #" + saved.getReference() : "");
        ledgerPostingService.postPayment(saved.getId(), accountType, saved.getAccountId(),
                saved.getPaymentDate(), saved.getAmountBase(), desc);

        return PaymentResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Payment p = loadOwned(id);
        ledgerPostingService.removePaymentEntries(p.getId());
        paymentRepository.delete(p);
    }

    private Payment loadOwned(Long id) {
        return paymentRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
    }
}
