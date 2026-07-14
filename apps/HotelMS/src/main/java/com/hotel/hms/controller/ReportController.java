package com.hotel.hms.controller;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import com.hotel.hms.service.BookingService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.*;
import java.util.*;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final BookingService bookingService;
    private final AgentRepository agentRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final CustomerRepository customerRepository;

    public ReportController(BookingService bookingService, AgentRepository agentRepository,
                            LedgerEntryRepository ledgerEntryRepository, CustomerRepository customerRepository) {
        this.bookingService = bookingService;
        this.agentRepository = agentRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/occupancy")
    public String occupancy(Model model,
                            @RequestParam(required = false) Integer year,
                            @RequestParam(required = false) Integer month,
                            @RequestParam(required = false) Long agentId) {
        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Booking> bookings;
        Agent selectedAgent = null;
        if (agentId != null) {
            selectedAgent = agentRepository.findById(agentId).orElseThrow();
            bookings = bookingService.findByAgent(selectedAgent).stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .filter(b -> !b.getCheckIn().isAfter(end) && !b.getCheckOut().isBefore(start))
                .toList();
        } else {
            bookings = bookingService.findBookingsInRange(start, end).stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .toList();
        }

        int daysInMonth = start.lengthOfMonth();
        Map<String, int[]> grid = new LinkedHashMap<>();
        for (Booking b : bookings) {
            String key = b.getAgent().getName() + " | " + b.getCustomer().getName() + " | " + b.getVoucherNo();
            int[] days = grid.computeIfAbsent(key, k -> new int[daysInMonth + 1]);
            for (int d = 1; d <= daysInMonth; d++) {
                LocalDate day = start.withDayOfMonth(d);
                if (!day.isBefore(b.getCheckIn()) && day.isBefore(b.getCheckOut())) {
                    days[d] += b.getNoOfRooms();
                }
            }
        }

        int[] dailyTotals = new int[daysInMonth + 1];
        Map<String, Integer> rowTotals = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> entry : grid.entrySet()) {
            int rowTotal = 0;
            for (int d = 1; d <= daysInMonth; d++) {
                dailyTotals[d] += entry.getValue()[d];
                rowTotal += entry.getValue()[d];
            }
            rowTotals.put(entry.getKey(), rowTotal);
        }

        model.addAttribute("year", year);
        model.addAttribute("month", month);
        model.addAttribute("monthName", Month.of(month).name());
        model.addAttribute("daysInMonth", daysInMonth);
        model.addAttribute("bookings", bookings);
        model.addAttribute("grid", grid);
        model.addAttribute("rowTotals", rowTotals);
        model.addAttribute("dailyTotals", dailyTotals);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("selectedAgent", selectedAgent);
        model.addAttribute("selectedAgentId", agentId);
        return "reports/occupancy";
    }

    @GetMapping("/occupancy/export")
    public void exportOccupancy(@RequestParam int year,
                                @RequestParam int month,
                                @RequestParam(required = false) Long agentId,
                                HttpServletResponse response) throws IOException {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        int daysInMonth = start.lengthOfMonth();

        List<Booking> bookings;
        if (agentId != null) {
            Agent agent = agentRepository.findById(agentId).orElseThrow();
            bookings = bookingService.findByAgent(agent).stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .filter(b -> !b.getCheckIn().isAfter(end) && !b.getCheckOut().isBefore(start))
                .toList();
        } else {
            bookings = bookingService.findBookingsInRange(start, end).stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .toList();
        }

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(Month.of(month).name() + " " + year);
            CellStyle headerStyle = wb.createCellStyle();
            Font hf = wb.createFont(); hf.setBold(true);
            headerStyle.setFont(hf);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row header = sheet.createRow(0);
            String[] cols = new String[7 + daysInMonth];
            cols[0] = "Agent"; cols[1] = "Customer"; cols[2] = "Voucher";
            cols[3] = "Check In"; cols[4] = "Check Out"; cols[5] = "Nights"; cols[6] = "Rooms";
            for (int d = 1; d <= daysInMonth; d++) cols[6 + d] = String.valueOf(d);
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (Booking b : bookings) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(b.getAgent().getName());
                row.createCell(1).setCellValue(b.getCustomer().getName());
                row.createCell(2).setCellValue(b.getVoucherNo());
                row.createCell(3).setCellValue(b.getCheckIn().toString());
                row.createCell(4).setCellValue(b.getCheckOut().toString());
                row.createCell(5).setCellValue(b.getNights());
                row.createCell(6).setCellValue(b.getNoOfRooms());
                for (int d = 1; d <= daysInMonth; d++) {
                    LocalDate day = start.withDayOfMonth(d);
                    if (!day.isBefore(b.getCheckIn()) && day.isBefore(b.getCheckOut())) {
                        row.createCell(6 + d).setCellValue(b.getNoOfRooms());
                    }
                }
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                "attachment; filename=occupancy_" + year + "_" + month + ".xlsx");
            wb.write(response.getOutputStream());
        }
    }

    @GetMapping("/ledger-summary")
    public String ledgerSummary(Model model) {
        List<Agent> agents = agentRepository.findAll();
        Map<String, Object> agentData = new LinkedHashMap<>();
        for (Agent agent : agents) {
            Map<String, Object> d = new HashMap<>();
            List<Customer> customers = customerRepository.findByAgentOrderByNameAsc(agent);
            d.put("customers", customers);
            d.put("agentBalance", ledgerEntryRepository.calculateAgentBalance(agent));
            agentData.put(agent.getName(), d);
        }
        model.addAttribute("agentData", agentData);
        return "reports/ledger-summary";
    }
}
