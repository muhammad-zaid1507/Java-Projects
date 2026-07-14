package com.hotel.hms.controller;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import com.hotel.hms.service.BookingService;
import com.hotel.hms.service.VoucherPdfService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.context.Context;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final VoucherPdfService pdfService;

    public BookingController(BookingService bookingService, AgentRepository agentRepository,
                             CustomerRepository customerRepository, RoomTypeRepository roomTypeRepository,
                             VoucherPdfService pdfService) {
        this.bookingService = bookingService;
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false) Long agentId,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String fromDate,
                       @RequestParam(required = false) String toDate) {
        java.time.LocalDate from = (fromDate != null && !fromDate.isBlank()) ? java.time.LocalDate.parse(fromDate) : null;
        java.time.LocalDate to = (toDate != null && !toDate.isBlank()) ? java.time.LocalDate.parse(toDate) : null;
        List<Booking> bookings = bookingService.search(q, agentId, status, from, to);
        model.addAttribute("bookings", bookings);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("q", q);
        model.addAttribute("selectedAgentId", agentId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        return "bookings/list";
    }

    @GetMapping("/new")
    public String newForm(Model model, @RequestParam(required = false) Long agentId) {
        Booking booking = new Booking();
        booking.setVoucherNo(bookingService.generateVoucherNo());
        model.addAttribute("booking", booking);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("selectedAgentId", agentId);
        if (agentId != null) {
            model.addAttribute("customers", customerRepository.findByAgentOrderByNameAsc(
                agentRepository.findById(agentId).orElseThrow()));
        }
        return "bookings/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Booking booking,
                       @RequestParam Long agentId,
                       @RequestParam Long customerId,
                       @RequestParam Long roomTypeId,
                       RedirectAttributes ra) {
        RoomType rt = roomTypeRepository.findById(roomTypeId).orElseThrow();
        booking.setRoomType(rt);
        try {
            bookingService.createBooking(booking, agentId, customerId);
            ra.addFlashAttribute("success", "Booking created successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/bookings";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Booking booking = bookingService.findById(id).orElseThrow();
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            ra.addFlashAttribute("error", "Cannot edit a cancelled booking.");
            return "redirect:/bookings";
        }
        model.addAttribute("booking", booking);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("customers", customerRepository.findByAgentOrderByNameAsc(booking.getAgent()));
        model.addAttribute("selectedAgentId", booking.getAgent().getId());
        return "bookings/form";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @ModelAttribute Booking booking,
                         @RequestParam Long agentId,
                         @RequestParam Long customerId,
                         @RequestParam Long roomTypeId,
                         RedirectAttributes ra) {
        Booking existing = bookingService.findById(id).orElseThrow();
        if (existing.getStatus() == Booking.Status.CANCELLED) {
            ra.addFlashAttribute("error", "Cannot edit a cancelled booking.");
            return "redirect:/bookings";
        }
        RoomType rt = roomTypeRepository.findById(roomTypeId).orElseThrow();
        booking.setRoomType(rt);
        try {
            bookingService.updateBooking(id, booking, agentId, customerId);
            ra.addFlashAttribute("success", "Booking updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        bookingService.cancelBooking(id);
        ra.addFlashAttribute("success", "Booking cancelled.");
        return "redirect:/bookings";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Booking booking = bookingService.findById(id).orElseThrow();
        model.addAttribute("booking", booking);
        return "bookings/view";
    }

    @GetMapping("/checkins")
    public String checkinsPage(Model model,
                               @RequestParam(required = false) String date) {
        LocalDate selected = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        model.addAttribute("selectedDate", selected);
        model.addAttribute("checkIns",  bookingService.findCheckInsOnDate(selected));
        model.addAttribute("checkOuts", bookingService.findCheckOutsOnDate(selected));
        return "bookings/checkins";
    }

    @GetMapping("/export.xlsx")
    public void exportExcel(@RequestParam(required = false) String q,
                            @RequestParam(required = false) Long agentId,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String fromDate,
                            @RequestParam(required = false) String toDate,
                            HttpServletResponse response) throws IOException {
        LocalDate from = (fromDate != null && !fromDate.isBlank()) ? LocalDate.parse(fromDate) : null;
        LocalDate to = (toDate != null && !toDate.isBlank()) ? LocalDate.parse(toDate) : null;
        List<Booking> bookings = bookingService.search(q, agentId, status, from, to);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Bookings");
            CellStyle headerStyle = wb.createCellStyle();
            Font hf = wb.createFont(); hf.setBold(true); headerStyle.setFont(hf);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] headers = {"Voucher", "Agent", "Customer", "Guest Name", "Room Type", "Rooms",
                                "Check In", "Check Out", "Nights", "Sale (SAR)", "Cost (SAR)", "Profit (SAR)", "Status"};
            Row hRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i); c.setCellValue(headers[i]); c.setCellStyle(headerStyle);
            }

            int r = 1;
            for (Booking b : bookings) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(b.getVoucherNo());
                row.createCell(1).setCellValue(b.getAgent().getName());
                row.createCell(2).setCellValue(b.getCustomer().getName());
                row.createCell(3).setCellValue(b.getGuestName() != null ? b.getGuestName() : "");
                row.createCell(4).setCellValue(b.getRoomType().getName());
                row.createCell(5).setCellValue(b.getNoOfRooms());
                row.createCell(6).setCellValue(b.getCheckIn().toString());
                row.createCell(7).setCellValue(b.getCheckOut().toString());
                row.createCell(8).setCellValue(b.getNights());
                row.createCell(9).setCellValue(b.getSaleAmount() != null ? b.getSaleAmount().doubleValue() : 0);
                row.createCell(10).setCellValue(b.getTotalAmount() != null ? b.getTotalAmount().doubleValue() : 0);
                row.createCell(11).setCellValue(b.getProfit() != null ? b.getProfit().doubleValue() : 0);
                row.createCell(12).setCellValue(b.getStatus().name());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=bookings.xlsx");
            wb.write(response.getOutputStream());
        }
    }

    @GetMapping("/checkins/export.xlsx")
    public void checkinsExcel(@RequestParam(required = false) String date,
                              @RequestParam(required = false) String customer,
                              HttpServletResponse response) throws IOException {
        LocalDate selected = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        String cq = (customer != null && !customer.isBlank()) ? customer.toLowerCase() : null;
        List<Booking> checkIns  = bookingService.findCheckInsOnDate(selected).stream()
            .filter(b -> cq == null || b.getCustomer().getName().toLowerCase().contains(cq)
                      || (b.getGuestName() != null && b.getGuestName().toLowerCase().contains(cq))
                      || b.getAgent().getName().toLowerCase().contains(cq))
            .toList();
        List<Booking> checkOuts = bookingService.findCheckOutsOnDate(selected).stream()
            .filter(b -> cq == null || b.getCustomer().getName().toLowerCase().contains(cq)
                      || (b.getGuestName() != null && b.getGuestName().toLowerCase().contains(cq))
                      || b.getAgent().getName().toLowerCase().contains(cq))
            .toList();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            CellStyle hStyle = wb.createCellStyle();
            Font hf = wb.createFont(); hf.setBold(true); hStyle.setFont(hf);
            hStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            hStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Arrivals sheet
            Sheet arrivals = wb.createSheet("Arrivals");
            String[] aHeaders = {"Voucher","Guest","Customer","Room Type","Rooms","Room No(s)","Agent","Nights","Check-Out"};
            Row aHdr = arrivals.createRow(0);
            for (int i = 0; i < aHeaders.length; i++) { Cell c = aHdr.createCell(i); c.setCellValue(aHeaders[i]); c.setCellStyle(hStyle); }
            int r = 1;
            for (Booking b : checkIns) {
                Row row = arrivals.createRow(r++);
                row.createCell(0).setCellValue(b.getVoucherNo());
                row.createCell(1).setCellValue(b.getGuestName() != null ? b.getGuestName() : "");
                row.createCell(2).setCellValue(b.getCustomer().getName());
                row.createCell(3).setCellValue(b.getRoomType().getName());
                row.createCell(4).setCellValue(b.getNoOfRooms());
                row.createCell(5).setCellValue(b.getRoomNumbers() != null ? b.getRoomNumbers() : "");
                row.createCell(6).setCellValue(b.getAgent().getName());
                row.createCell(7).setCellValue(b.getNights());
                row.createCell(8).setCellValue(b.getCheckOut().toString());
            }
            for (int i = 0; i < aHeaders.length; i++) arrivals.autoSizeColumn(i);

            // Departures sheet
            Sheet departures = wb.createSheet("Departures");
            String[] dHeaders = {"Voucher","Guest","Customer","Room Type","Rooms","Room No(s)","Agent","Check-In"};
            Row dHdr = departures.createRow(0);
            for (int i = 0; i < dHeaders.length; i++) { Cell c = dHdr.createCell(i); c.setCellValue(dHeaders[i]); c.setCellStyle(hStyle); }
            r = 1;
            for (Booking b : checkOuts) {
                Row row = departures.createRow(r++);
                row.createCell(0).setCellValue(b.getVoucherNo());
                row.createCell(1).setCellValue(b.getGuestName() != null ? b.getGuestName() : "");
                row.createCell(2).setCellValue(b.getCustomer().getName());
                row.createCell(3).setCellValue(b.getRoomType().getName());
                row.createCell(4).setCellValue(b.getNoOfRooms());
                row.createCell(5).setCellValue(b.getRoomNumbers() != null ? b.getRoomNumbers() : "");
                row.createCell(6).setCellValue(b.getAgent().getName());
                row.createCell(7).setCellValue(b.getCheckIn().toString());
            }
            for (int i = 0; i < dHeaders.length; i++) departures.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fname = "checkins-" + selected + (cq != null ? "-" + cq : "") + ".xlsx";
            response.setHeader("Content-Disposition", "attachment; filename=" + fname);
            wb.write(response.getOutputStream());
        }
    }

    @GetMapping("/checkins/export.pdf")
    public void checkinsPdf(@RequestParam(required = false) String date,
                            @RequestParam(required = false) String customer,
                            HttpServletResponse response) throws Exception {
        LocalDate selected = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        String cq = (customer != null && !customer.isBlank()) ? customer.toLowerCase() : null;
        List<Booking> checkIns = bookingService.findCheckInsOnDate(selected).stream()
            .filter(b -> cq == null || b.getCustomer().getName().toLowerCase().contains(cq)
                      || (b.getGuestName() != null && b.getGuestName().toLowerCase().contains(cq))
                      || b.getAgent().getName().toLowerCase().contains(cq))
            .toList();
        List<Booking> checkOuts = bookingService.findCheckOutsOnDate(selected).stream()
            .filter(b -> cq == null || b.getCustomer().getName().toLowerCase().contains(cq)
                      || (b.getGuestName() != null && b.getGuestName().toLowerCase().contains(cq))
                      || b.getAgent().getName().toLowerCase().contains(cq))
            .toList();
        Context ctx = new Context();
        ctx.setVariable("checkIns",  checkIns);
        ctx.setVariable("checkOuts", checkOuts);
        ctx.setVariable("date", selected.toString());
        ctx.setVariable("customerFilter", customer != null && !customer.isBlank() ? customer : null);
        ctx.setVariable("generatedOn", LocalDate.now().toString());
        ctx.setVariable("hotelName", "Gulnar Taiba Hotel");
        byte[] pdf = pdfService.renderPdf("bookings/checkins-pdf", ctx);
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        String fname = "checkins-" + selected + (cq != null ? "-" + cq : "") + ".pdf";
        response.setHeader("Content-Disposition", "inline; filename=" + fname);
        response.getOutputStream().write(pdf);
    }

    @GetMapping("/customers-by-agent")
    @ResponseBody
    public List<java.util.Map<String, Object>> customersByAgent(@RequestParam Long agentId) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        return customerRepository.findByAgentOrderByNameAsc(agent).stream()
            .map(c -> java.util.Map.<String, Object>of("id", c.getId(), "name", c.getName()))
            .toList();
    }
}
