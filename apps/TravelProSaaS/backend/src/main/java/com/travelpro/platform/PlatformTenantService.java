package com.travelpro.platform;

import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.platform.dto.TenantSummaryResponse;
import com.travelpro.report.ReportRepository;
import com.travelpro.report.projection.SalesSummaryView;
import com.travelpro.tenant.Tenant;
import com.travelpro.tenant.TenantRepository;
import com.travelpro.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Cross-tenant administration for the platform (vendor) admin console. Unlike every
 * other service in the app, these methods take a tenant id explicitly rather than
 * reading it from TenantContext, because a platform admin operates over all agencies.
 */
@Service
public class PlatformTenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final com.travelpro.booking.BookingRepository bookingRepository;
    private final ReportRepository reportRepository;

    public PlatformTenantService(TenantRepository tenantRepository, UserRepository userRepository,
                                 com.travelpro.booking.BookingRepository bookingRepository,
                                 ReportRepository reportRepository) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public List<TenantSummaryResponse> listTenants() {
        LocalDate from = LocalDate.now().withDayOfMonth(1).withMonth(1);
        LocalDate to = LocalDate.now();
        return tenantRepository.findAll().stream()
                .map(t -> toSummary(t, from, to))
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantSummaryResponse getTenant(Long id) {
        Tenant t = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found: " + id));
        return toSummary(t, LocalDate.now().withDayOfMonth(1).withMonth(1), LocalDate.now());
    }

    @Transactional
    public TenantSummaryResponse updateStatus(Long id, Tenant.TenantStatus status) {
        Tenant t = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found: " + id));
        t.setStatus(status);
        tenantRepository.save(t);
        return toSummary(t, LocalDate.now().withDayOfMonth(1).withMonth(1), LocalDate.now());
    }

    private TenantSummaryResponse toSummary(Tenant t, LocalDate from, LocalDate to) {
        long userCount = userRepository.countByTenantId(t.getId());
        long bookingCount = bookingRepository.countByTenantId(t.getId());
        SalesSummaryView summary = reportRepository.summary(t.getId(), from, to);
        BigDecimal sale = summary.getTotalSale() != null ? summary.getTotalSale() : BigDecimal.ZERO;
        BigDecimal cost = summary.getTotalCost() != null ? summary.getTotalCost() : BigDecimal.ZERO;

        return new TenantSummaryResponse(
                t.getId(), t.getName(), t.getSlug(), t.getContactEmail(), t.getContactPhone(),
                t.getBaseCurrency(), t.getStatus().name(), userCount, bookingCount,
                sale, sale.subtract(cost), t.getCreatedAt());
    }
}
