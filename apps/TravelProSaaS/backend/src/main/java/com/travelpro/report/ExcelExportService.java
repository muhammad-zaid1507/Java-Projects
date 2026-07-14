package com.travelpro.report;

import com.travelpro.booking.Booking;
import com.travelpro.booking.BookingRepository;
import com.travelpro.booking.HotelBooking;
import com.travelpro.booking.Ticket;
import com.travelpro.booking.Visa;
import com.travelpro.customer.Customer;
import com.travelpro.customer.CustomerRepository;
import com.travelpro.supplier.Supplier;
import com.travelpro.supplier.SupplierRepository;
import com.travelpro.tenant.TenantContext;
import com.travelpro.tenant.TenantRepository;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds .xlsx exports of bookings. Per-row money columns always show the amount in the
 * booking's OWN transaction currency (what the user actually typed) - this is what an
 * agent expects to see next to a single ticket. Only the grand TOTAL row converts to the
 * agency's base currency (since summing mixed currencies directly would be meaningless),
 * and that row is labelled with the base currency so it's never mistaken for the same
 * currency as the rows above it.
 */
@Service
public class ExcelExportService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final TenantRepository tenantRepository;

    public ExcelExportService(BookingRepository bookingRepository,
                              CustomerRepository customerRepository,
                              SupplierRepository supplierRepository,
                              TenantRepository tenantRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public byte[] bookingsWorkbook(LocalDate from, LocalDate to) {
        Long tenantId = TenantContext.requireTenantId();
        String baseCurrency = baseCurrencyOf(tenantId);
        List<Booking> bookings = bookingRepository
                .findByTenantIdAndBookingDateBetweenOrderByBookingDateAscIdAsc(tenantId, from, to);

        Map<Long, String> customerNames = customerRepository.findByTenantId(tenantId).stream()
                .collect(Collectors.toMap(Customer::getId, Customer::getName));
        Map<Long, String> supplierNames = supplierRepository.findByTenantId(tenantId).stream()
                .collect(Collectors.toMap(Supplier::getId, Supplier::getName));

        try (Workbook wb = new XSSFWorkbook()) {
            CellStyle header = headerStyle(wb);
            CellStyle money = moneyStyle(wb);

            Sheet sheet = wb.createSheet("Bookings");
            String[] cols = {"Reference", "Type", "Date", "Status", "Customer", "Supplier",
                    "Currency", "Cost", "Sale", "Profit/Loss", "Details"};
            Row headRow = sheet.createRow(0);
            for (int i = 0; i < cols.length; i++) {
                Cell c = headRow.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(header);
            }

            BigDecimal totalCostBase = BigDecimal.ZERO, totalSaleBase = BigDecimal.ZERO, totalProfitBase = BigDecimal.ZERO;
            int r = 1;
            for (Booking b : bookings) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(b.getReference());
                row.createCell(1).setCellValue(b.getServiceType() != null ? b.getServiceType().name() : "");
                row.createCell(2).setCellValue(String.valueOf(b.getBookingDate()));
                row.createCell(3).setCellValue(b.getStatus().name());
                row.createCell(4).setCellValue(customerNames.getOrDefault(b.getCustomerId(), "#" + b.getCustomerId()));
                row.createCell(5).setCellValue(b.getSupplierId() != null
                        ? supplierNames.getOrDefault(b.getSupplierId(), "#" + b.getSupplierId()) : "");
                row.createCell(6).setCellValue(b.getCurrency());
                // Per-row: the booking's own currency amounts (exactly what was typed).
                moneyCell(row, 7, b.getCostAmount(), money);
                moneyCell(row, 8, b.getSaleAmount(), money);
                moneyCell(row, 9, b.getProfit(), money);
                row.createCell(10).setCellValue(detailsOf(b));

                totalCostBase = totalCostBase.add(nz(b.getCostAmountBase()));
                totalSaleBase = totalSaleBase.add(nz(b.getSaleAmountBase()));
                totalProfitBase = totalProfitBase.add(nz(b.getProfitBase()));
            }

            // Totals row: converted to the agency base currency (mixing currencies would
            // otherwise be meaningless), clearly labelled so it isn't confused with the
            // per-row transaction-currency figures above.
            Row totals = sheet.createRow(r + 1);
            Cell lbl = totals.createCell(6);
            lbl.setCellValue("TOTAL (" + baseCurrency + ")");
            lbl.setCellStyle(header);
            moneyCell(totals, 7, totalCostBase, money);
            moneyCell(totals, 8, totalSaleBase, money);
            moneyCell(totals, 9, totalProfitBase, money);

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to build Excel export", e);
        }
    }

    /**
     * Ticket register in the classic agency layout: PAX Name, Ticket No, Sector, C/O,
     * Issue From, EXO#, Purchase, Sale, Profit/Loss - with a yellow date-separator row
     * whenever the booking date changes, matching how agencies track tickets in Excel.
     * C/O is the linked Customer's name and Issue From is the linked Supplier's name
     * (not free text) so this always agrees with the Customers/Suppliers records.
     */
    @Transactional(readOnly = true)
    public byte[] ticketsWorkbook(LocalDate from, LocalDate to) {
        Long tenantId = TenantContext.requireTenantId();
        String baseCurrency = baseCurrencyOf(tenantId);
        List<Booking> bookings = bookingRepository
                .findByTenantIdAndBookingDateBetweenOrderByBookingDateAscIdAsc(tenantId, from, to)
                .stream()
                .filter(b -> b instanceof Ticket)
                .toList();

        Map<Long, String> customerNames = customerRepository.findByTenantId(tenantId).stream()
                .collect(Collectors.toMap(Customer::getId, Customer::getName));
        Map<Long, String> supplierNames = supplierRepository.findByTenantId(tenantId).stream()
                .collect(Collectors.toMap(Supplier::getId, Supplier::getName));

        try (Workbook wb = new XSSFWorkbook()) {
            CellStyle header = headerStyle(wb);
            CellStyle money = moneyStyle(wb);
            CellStyle dateBar = dateBarStyle(wb);

            Sheet sheet = wb.createSheet("Tickets");
            String[] cols = {"PAX Name", "Ticket No", "Sector", "C/O", "Issue From", "EXO#",
                    "Purchase", "Sale", "Profit/Loss"};
            Row headRow = sheet.createRow(0);
            for (int i = 0; i < cols.length; i++) {
                Cell c = headRow.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(header);
            }

            BigDecimal totalCostBase = BigDecimal.ZERO, totalSaleBase = BigDecimal.ZERO, totalProfitBase = BigDecimal.ZERO;
            int r = 1;
            LocalDate lastDate = null;

            for (Booking b : bookings) {
                Ticket t = (Ticket) b;

                if (lastDate == null || !lastDate.equals(b.getBookingDate())) {
                    Row bar = sheet.createRow(r++);
                    Cell barCell = bar.createCell(0);
                    barCell.setCellValue(b.getBookingDate().toString());
                    barCell.setCellStyle(dateBar);
                    for (int i = 1; i < cols.length; i++) {
                        Cell filler = bar.createCell(i);
                        filler.setCellStyle(dateBar);
                    }
                    sheet.addMergedRegion(new CellRangeAddress(bar.getRowNum(), bar.getRowNum(), 0, cols.length - 1));
                    lastDate = b.getBookingDate();
                }

                Row row = sheet.createRow(r++);
                String paxName = t.getPassengerName() != null ? t.getPassengerName()
                        : customerNames.getOrDefault(b.getCustomerId(), "#" + b.getCustomerId());
                row.createCell(0).setCellValue(paxName);
                row.createCell(1).setCellValue(nvl(t.getTicketNumber()));
                row.createCell(2).setCellValue(t.getSector() != null ? t.getSector()
                        : sector(t.getOrigin(), t.getDestination()));
                // C/O = the booking's linked Customer; Issue From = the booking's linked Supplier.
                row.createCell(3).setCellValue(customerNames.getOrDefault(b.getCustomerId(), "#" + b.getCustomerId()));
                row.createCell(4).setCellValue(b.getSupplierId() != null
                        ? supplierNames.getOrDefault(b.getSupplierId(), "#" + b.getSupplierId()) : "");
                row.createCell(5).setCellValue(nvl(t.getExoNumber()));
                // Per-row: the ticket's own transaction-currency amounts (what was typed).
                moneyCell(row, 6, b.getCostAmount(), money);
                moneyCell(row, 7, b.getSaleAmount(), money);
                moneyCell(row, 8, b.getProfit(), money);

                totalCostBase = totalCostBase.add(nz(b.getCostAmountBase()));
                totalSaleBase = totalSaleBase.add(nz(b.getSaleAmountBase()));
                totalProfitBase = totalProfitBase.add(nz(b.getProfitBase()));
            }

            Row totals = sheet.createRow(r + 1);
            Cell lbl = totals.createCell(5);
            lbl.setCellValue("TOTAL (" + baseCurrency + ")");
            lbl.setCellStyle(header);
            moneyCell(totals, 6, totalCostBase, money);
            moneyCell(totals, 7, totalSaleBase, money);
            moneyCell(totals, 8, totalProfitBase, money);

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to build ticket register export", e);
        }
    }

    private String baseCurrencyOf(Long tenantId) {
        return tenantRepository.findById(tenantId).map(t -> t.getBaseCurrency()).orElse("USD");
    }

    private CellStyle dateBarStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        s.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN);
        Font f = wb.createFont();
        f.setBold(true);
        s.setFont(f);
        return s;
    }

    private String nvl(String v) {
        return v != null ? v : "";
    }

    private void moneyCell(Row row, int col, BigDecimal value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(nz(value).doubleValue());
        c.setCellStyle(style);
    }

    private CellStyle headerStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setBold(true);
        s.setFont(f);
        return s;
    }

    private CellStyle moneyStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        s.setDataFormat(wb.createDataFormat().getFormat("#,##0.00"));
        return s;
    }

    private String detailsOf(Booking b) {
        if (b instanceof Ticket t) {
            return join("PNR", t.getPnr(), "Airline", t.getAirline(),
                    "Sector", t.getSector() != null ? t.getSector() : sector(t.getOrigin(), t.getDestination()),
                    "Pax", t.getPassengerName());
        } else if (b instanceof Visa v) {
            return join("Applicant", v.getApplicantName(), "Country", v.getCountry(),
                    "Type", v.getVisaType(), "Status", v.getApplicationStatus());
        } else if (b instanceof HotelBooking h) {
            return join("Guest", h.getGuestName(), "Hotel", h.getHotelName(),
                    "City", h.getCity(), "Nights", h.getNights() == null ? null : String.valueOf(h.getNights()));
        }
        return "";
    }

    private String sector(String o, String d) {
        if (o == null && d == null) return null;
        return (o == null ? "?" : o) + " -> " + (d == null ? "?" : d);
    }

    private String join(String... kv) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            String value = kv[i + 1];
            if (value != null && !value.isBlank()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(kv[i]).append(": ").append(value);
            }
        }
        return sb.toString();
    }

    private BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }
}
