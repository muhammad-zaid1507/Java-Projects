package com.travelpro.report;

import com.travelpro.report.dto.DashboardResponse;
import com.travelpro.report.dto.ProfitLine;
import com.travelpro.report.dto.ProfitLossResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Financial reporting - restricted to roles that handle money. */
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('OWNER', 'MANAGER', 'ACCOUNTANT')")
public class ReportController {

    private final ReportService reportService;
    private final ExcelExportService excelExportService;

    public ReportController(ReportService reportService, ExcelExportService excelExportService) {
        this.reportService = reportService;
        this.excelExportService = excelExportService;
    }

    /** Downloads all bookings in the range as an .xlsx workbook. */
    @GetMapping("/bookings.xlsx")
    public ResponseEntity<byte[]> bookingsExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate f = from != null ? from : LocalDate.now().withDayOfMonth(1).withMonth(1);
        LocalDate t = to != null ? to : LocalDate.now();
        byte[] bytes = excelExportService.bookingsWorkbook(f, t);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bookings-" + f + "-to-" + t + ".xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    /** Downloads the ticket register (PAX/Sector/C/O/Issue From/EXO#/Purchase/Sale/Profit) as .xlsx. */
    @GetMapping("/tickets.xlsx")
    public ResponseEntity<byte[]> ticketsExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate f = from != null ? from : LocalDate.now().withDayOfMonth(1).withMonth(1);
        LocalDate t = to != null ? to : LocalDate.now();
        byte[] bytes = excelExportService.ticketsWorkbook(f, t);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tickets-" + f + "-to-" + t + ".xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    /** Dashboard summary: totals, receivables/payables, per-service and monthly breakdowns. */
    @GetMapping("/dashboard")
    public DashboardResponse dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.dashboard(from, to);
    }

    /** Profit & loss broken down by service type. */
    @GetMapping("/profit-loss")
    public ProfitLossResponse profitLoss(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.profitLoss(from, to);
    }

    /** Monthly sales/profit series. */
    @GetMapping("/monthly")
    public List<ProfitLine> monthly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.monthlyReport(from, to);
    }
}
