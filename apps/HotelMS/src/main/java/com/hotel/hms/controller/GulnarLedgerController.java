package com.hotel.hms.controller;

import com.hotel.hms.entity.Agent;
import com.hotel.hms.entity.GulnarLedgerEntry;
import com.hotel.hms.repository.AgentRepository;
import com.hotel.hms.service.GulnarLedgerService;
import com.hotel.hms.service.VoucherPdfService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/gulnar")
public class GulnarLedgerController {

    private final GulnarLedgerService gulnarLedgerService;
    private final AgentRepository agentRepository;
    private final VoucherPdfService pdfService;

    public GulnarLedgerController(GulnarLedgerService gulnarLedgerService,
                                   AgentRepository agentRepository,
                                   VoucherPdfService pdfService) {
        this.gulnarLedgerService = gulnarLedgerService;
        this.agentRepository = agentRepository;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String overview(Model model) {
        List<Agent> agents = agentRepository.findAll();
        Map<Long, BigDecimal> balances = new LinkedHashMap<>();
        for (Agent a : agents) {
            balances.put(a.getId(), gulnarLedgerService.getBalance(a));
        }
        model.addAttribute("agents", agents);
        model.addAttribute("balances", balances);
        model.addAttribute("totalRevenue",   gulnarLedgerService.getTotalRevenue());
        model.addAttribute("totalCost",      gulnarLedgerService.getTotalCost());
        model.addAttribute("totalProfit",    gulnarLedgerService.getTotalProfit());
        model.addAttribute("gulnarRoomCost", gulnarLedgerService.getGulnarRoomCost());
        return "gulnar/overview";
    }

    @GetMapping("/agent/{agentId}")
    public String agentDetail(@PathVariable Long agentId, Model model) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        List<GulnarLedgerEntry> entries = gulnarLedgerService.findByAgent(agent);
        model.addAttribute("agent", agent);
        model.addAttribute("entries", entries);
        return "gulnar/agent";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        buildReportModel(model);
        return "gulnar/reports";
    }

    @GetMapping("/reports/pdf")
    public void reportsPdf(HttpServletResponse response) throws Exception {
        Context ctx = new Context();
        buildReportContext(ctx);
        byte[] pdf = pdfService.renderPdf("gulnar/reports-pdf", ctx);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=gulnar-report.pdf");
        response.getOutputStream().write(pdf);
    }

    private Map<String, Object> buildReportData() {
        List<Agent> agents = agentRepository.findAll();
        List<GulnarLedgerEntry> all = gulnarLedgerService.findAll();

        Map<Long, BigDecimal> agentRevenue = new LinkedHashMap<>();
        Map<Long, BigDecimal> agentCost    = new LinkedHashMap<>();
        Map<Long, BigDecimal> agentProfit  = new LinkedHashMap<>();
        for (Agent a : agents) {
            BigDecimal rev  = BigDecimal.ZERO;
            BigDecimal cost = BigDecimal.ZERO;
            for (GulnarLedgerEntry e : all) {
                if (!e.getAgent().getId().equals(a.getId())) continue;
                if (e.getEntryType() == GulnarLedgerEntry.EntryType.CHARGE) {
                    rev  = rev.add(e.getDebit() != null ? e.getDebit() : BigDecimal.ZERO);
                    cost = cost.add(e.getGulnarCost() != null ? e.getGulnarCost() : BigDecimal.ZERO);
                } else if (e.getEntryType() == GulnarLedgerEntry.EntryType.CANCELLATION) {
                    rev  = rev.subtract(e.getCredit() != null ? e.getCredit() : BigDecimal.ZERO);
                    cost = cost.add(e.getGulnarCost() != null ? e.getGulnarCost() : BigDecimal.ZERO);
                }
            }
            agentRevenue.put(a.getId(), rev);
            agentCost.put(a.getId(), cost);
            agentProfit.put(a.getId(), rev.subtract(cost));
        }

        Map<String, BigDecimal> monthlyRevenue = new LinkedHashMap<>();
        Map<String, BigDecimal> monthlyCost    = new LinkedHashMap<>();
        Map<String, BigDecimal> monthlyProfit  = new LinkedHashMap<>();
        for (GulnarLedgerEntry e : all) {
            if (e.getEntryType() != GulnarLedgerEntry.EntryType.CHARGE &&
                e.getEntryType() != GulnarLedgerEntry.EntryType.CANCELLATION) continue;
            String key = e.getEntryDate().getMonth()
                           .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                         + " " + e.getEntryDate().getYear();
            BigDecimal rev  = e.getEntryType() == GulnarLedgerEntry.EntryType.CHARGE
                              ? (e.getDebit() != null ? e.getDebit() : BigDecimal.ZERO)
                              : (e.getCredit() != null ? e.getCredit().negate() : BigDecimal.ZERO);
            BigDecimal cost = e.getGulnarCost() != null ? e.getGulnarCost() : BigDecimal.ZERO;
            monthlyRevenue.merge(key, rev,  BigDecimal::add);
            monthlyCost.merge(key, cost, BigDecimal::add);
        }
        for (String k : monthlyRevenue.keySet()) {
            monthlyProfit.put(k, monthlyRevenue.getOrDefault(k, BigDecimal.ZERO)
                                    .subtract(monthlyCost.getOrDefault(k, BigDecimal.ZERO)));
        }

        List<GulnarLedgerEntry> charges = all.stream()
            .filter(e -> e.getEntryType() == GulnarLedgerEntry.EntryType.CHARGE ||
                         e.getEntryType() == GulnarLedgerEntry.EntryType.CANCELLATION)
            .collect(Collectors.toList());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("agents",         agents);
        data.put("agentRevenue",   agentRevenue);
        data.put("agentCost",      agentCost);
        data.put("agentProfit",    agentProfit);
        data.put("monthlyRevenue", monthlyRevenue);
        data.put("monthlyCost",    monthlyCost);
        data.put("monthlyProfit",  monthlyProfit);
        data.put("charges",        charges);
        data.put("totalRevenue",   gulnarLedgerService.getTotalRevenue());
        data.put("totalCost",      gulnarLedgerService.getTotalCost());
        data.put("totalProfit",    gulnarLedgerService.getTotalProfit());
        data.put("generatedOn",    LocalDate.now());
        return data;
    }

    private void buildReportModel(Model model) {
        buildReportData().forEach(model::addAttribute);
    }

    private void buildReportContext(Context ctx) {
        buildReportData().forEach(ctx::setVariable);
    }

    @GetMapping("/reports/export.xlsx")
    public void reportsExcel(HttpServletResponse response) throws Exception {
        List<GulnarLedgerEntry> all = gulnarLedgerService.findAll();
        List<GulnarLedgerEntry> charges = all.stream()
            .filter(e -> e.getEntryType() == GulnarLedgerEntry.EntryType.CHARGE ||
                         e.getEntryType() == GulnarLedgerEntry.EntryType.CANCELLATION)
            .collect(Collectors.toList());

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Gulnar Report");
            CellStyle headerStyle = wb.createCellStyle();
            Font hf = wb.createFont(); hf.setBold(true); headerStyle.setFont(hf);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] headers = {"Date", "Agent", "Voucher", "Description", "Sale (SAR)", "Gulnar Cost (SAR)", "Profit (SAR)", "Type"};
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i); c.setCellValue(headers[i]); c.setCellStyle(headerStyle);
            }
            int r = 1;
            for (GulnarLedgerEntry e : charges) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(e.getEntryDate().toString());
                row.createCell(1).setCellValue(e.getAgent().getName());
                row.createCell(2).setCellValue(e.getBooking() != null ? e.getBooking().getVoucherNo() : "");
                row.createCell(3).setCellValue(e.getDescription() != null ? e.getDescription() : "");
                double sale = e.getDebit() != null ? e.getDebit().doubleValue() : 0;
                double cost = e.getGulnarCost() != null ? e.getGulnarCost().doubleValue() : 0;
                row.createCell(4).setCellValue(sale);
                row.createCell(5).setCellValue(cost);
                row.createCell(6).setCellValue(sale - cost);
                row.createCell(7).setCellValue(e.getEntryType().name());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=gulnar-report.xlsx");
            wb.write(response.getOutputStream());
        }
    }

    @PostMapping("/agent/{agentId}/payment")
    public String recordPayment(@PathVariable Long agentId,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) String date,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes ra) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            ra.addFlashAttribute("error", "Payment amount must be greater than zero.");
            return "redirect:/gulnar/agent/" + agentId;
        }
        LocalDate payDate = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        gulnarLedgerService.recordPayment(agentId, amount, payDate, notes);
        ra.addFlashAttribute("success", "Payment of SAR " + amount + " recorded.");
        return "redirect:/gulnar/agent/" + agentId;
    }
}
