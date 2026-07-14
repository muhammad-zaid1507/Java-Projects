package com.travelpro.booking;

import com.travelpro.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Base for every sold service. One physical table ({@code booking}) holds tickets,
 * visas and hotels, distinguished by the {@code service_type} discriminator; each
 * subtype's own fields are nullable columns on the same table.
 *
 * <p>Money model: the deal is priced in {@code currency}; {@code exchangeRate} converts
 * that into the agency's base currency, and the {@code *_base} amounts are stored so
 * profit/loss reports never need to re-convert. <b>Profit = saleBase − costBase.</b>
 */
@Entity
@Table(name = "booking")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "service_type", length = 20)
@Getter
@Setter
public abstract class Booking extends TenantAwareEntity {

    /** Mirror of the discriminator, exposed read-only for queries/responses. */
    @Column(name = "service_type", insertable = false, updatable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "supplier_id")
    private Long supplierId;

    /** Human-friendly booking reference, unique per tenant. */
    @Column(nullable = false, length = 40)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(nullable = false)
    private LocalDate bookingDate = LocalDate.now();

    // ----- Money -----
    @Column(nullable = false, length = 3)
    private String currency = "USD";

    /** Multiplier from transaction currency to the agency base currency (1 if same). */
    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal costAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal saleAmount = BigDecimal.ZERO;

    @Column(name = "cost_amount_base", nullable = false, precision = 18, scale = 2)
    private BigDecimal costAmountBase = BigDecimal.ZERO;

    @Column(name = "sale_amount_base", nullable = false, precision = 18, scale = 2)
    private BigDecimal saleAmountBase = BigDecimal.ZERO;

    @Column(length = 1000)
    private String notes;

    /** Recomputes the base-currency amounts from currency amounts and the rate. */
    public void recomputeBaseAmounts() {
        BigDecimal rate = exchangeRate != null ? exchangeRate : BigDecimal.ONE;
        this.costAmountBase = nz(costAmount).multiply(rate).setScale(2, RoundingMode.HALF_UP);
        this.saleAmountBase = nz(saleAmount).multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Profit in base currency. */
    public BigDecimal getProfitBase() {
        return nz(saleAmountBase).subtract(nz(costAmountBase));
    }

    /** Profit in the booking's own transaction currency (what the user actually typed). */
    public BigDecimal getProfit() {
        return nz(saleAmount).subtract(nz(costAmount));
    }

    private static BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }
}
