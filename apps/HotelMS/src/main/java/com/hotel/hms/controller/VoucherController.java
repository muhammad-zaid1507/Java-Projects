package com.hotel.hms.controller;

import com.hotel.hms.entity.Booking;
import com.hotel.hms.service.BookingService;
import com.hotel.hms.service.VoucherPdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.thymeleaf.context.Context;

@Controller
@RequestMapping("/bookings")
public class VoucherController {

    private final BookingService bookingService;
    private final VoucherPdfService voucherPdfService;

    public VoucherController(BookingService bookingService, VoucherPdfService voucherPdfService) {
        this.bookingService = bookingService;
        this.voucherPdfService = voucherPdfService;
    }

    @GetMapping("/{id}/voucher")
    public String voucherHtml(@PathVariable Long id, Model model) {
        Booking booking = bookingService.findById(id).orElseThrow();
        Context ctx = voucherPdfService.buildContext(booking);
        model.addAllAttributes(ctx.getVariableNames().stream()
            .collect(java.util.stream.Collectors.toMap(k -> k, ctx::getVariable)));
        return "voucher/voucher";
    }

    @GetMapping("/{id}/voucher.pdf")
    public ResponseEntity<byte[]> voucherPdf(@PathVariable Long id) {
        Booking booking = bookingService.findById(id).orElseThrow();
        try {
            byte[] pdf = voucherPdfService.generate(booking);
            String filename = "voucher-" + booking.getVoucherNo() + ".pdf";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        }
    }
}
