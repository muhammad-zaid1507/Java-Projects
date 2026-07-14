package com.travelpro.report;

import com.travelpro.ledger.AccountType;
import com.travelpro.ledger.LedgerService;
import com.travelpro.ledger.dto.AccountBalanceResponse;
import com.travelpro.report.dto.DashboardResponse;
import com.travelpro.report.dto.ProfitLine;
import com.travelpro.report.dto.ProfitLossResponse;
import com.travelpro.report.projection.MonthlySalesView;
import com.travelpro.report.projection.SalesSummaryView;
import com.travelpro.report.projection.ServiceTypeSalesView;
import com.travelpro.tenant.TenantContext;
import com.travelpro.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final LedgerService ledgerService;
    private final TenantRepository tenantRepository;

    public ReportService(ReportRepository reportRepository, LedgerService ledgerService,
                         TenantRepository tenantRepository) {
        this.reportRepository = reportRepository;
        this.ledgerService = ledgerService;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(LocalDate from, LocalDate to) {
        Long tenantId = TenantContext.requireTenantId();
        from = defaultFrom(from);
        to = defaultTo(to);

        SalesSummaryView s = reportRepository.summary(tenantId, from, to);
        BigDecimal totalSale = nz(s.getTotalSale());
        BigDecimal totalCost = nz(s.getTotalCost());

        return new DashboardResponse(
                baseCurrency(tenantId), from, to,
                totalSale, totalCost, totalSale.subtract(totalCost), s.getBookingCount(),
                totalReceivable(), totalPayable(),
                byServiceType(tenantId, from, to),
                monthly(tenantId, from, to));
    }

    @Transactional(readOnly = true)
    public ProfitLossResponse profitLoss(LocalDate from, LocalDate to) {
        Long tenantId = TenantContext.requireTenantId();
        from = defaultFrom(from);
        to = defaultTo(to);

        List<ProfitLine> lines = byServiceType(tenantId, from, to);
        BigDecimal totalSale = lines.stream().map(ProfitLine::sale).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCost = lines.stream().map(ProfitLine::cost).reduce(BigDecimal.ZERO, BigDecimal::add);
        long count = lines.stream().mapToLong(ProfitLine::count).sum();

        return new ProfitLossResponse(
                baseCurrency(tenantId), from, to, lines,
                totalSale, totalCost, totalSale.subtract(totalCost), count);
    }

    @Transactional(readOnly = true)
    public List<ProfitLine> monthlyReport(LocalDate from, LocalDate to) {
        Long tenantId = TenantContext.requireTenantId();
        return monthly(tenantId, defaultFrom(from), defaultTo(to));
    }

    // ----- helpers -----

    private List<ProfitLine> byServiceType(Long tenantId, LocalDate from, LocalDate to) {
        return reportRepository.byServiceType(tenantId, from, to).stream()
                .map(v -> ProfitLine.of(v.getServiceType().name(),
                        v.getTotalSale(), v.getTotalCost(), v.getBookingCount()))
                .toList();
    }

    private List<ProfitLine> monthly(Long tenantId, LocalDate from, LocalDate to) {
        return reportRepository.monthly(tenantId, from, to).stream()
                .map(this::toMonthLine)
                .toList();
    }

    private ProfitLine toMonthLine(MonthlySalesView v) {
        String label = String.format("%04d-%02d", v.getYr(), v.getMon());
        return ProfitLine.of(label, v.getTotalSale(), v.getTotalCost(), v.getBookingCount());
    }

    /** Sum of positive customer balances (money customers still owe us). */
    private BigDecimal totalReceivable() {
        return ledgerService.balances(AccountType.CUSTOMER).stream()
                .map(AccountBalanceResponse::balance)
                .filter(b -> b.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Sum of positive supplier balances (money we still owe suppliers). */
    private BigDecimal totalPayable() {
        return ledgerService.balances(AccountType.SUPPLIER).stream()
                .map(AccountBalanceResponse::balance)
                .filter(b -> b.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String baseCurrency(Long tenantId) {
        return tenantRepository.findById(tenantId).map(t -> t.getBaseCurrency()).orElse("USD");
    }

    private LocalDate defaultFrom(LocalDate from) {
        // Default window: start of the current calendar year.
        return from != null ? from : LocalDate.now().withDayOfMonth(1).withMonth(1);
    }

    private LocalDate defaultTo(LocalDate to) {
        return to != null ? to : LocalDate.now();
    }

    private BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }
}
