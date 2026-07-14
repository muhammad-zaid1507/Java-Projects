package com.hotel.hms.controller;

import com.hotel.hms.entity.Vendor;
import com.hotel.hms.entity.VendorLedgerEntry;
import com.hotel.hms.entity.RoomPurchase;
import com.hotel.hms.repository.AgentRepository;
import com.hotel.hms.service.VendorService;
import com.hotel.hms.service.VoucherPdfService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/vendors")
public class VendorController {

    private final VendorService vendorService;
    private final VoucherPdfService pdfService;
    private final AgentRepository agentRepository;

    public VendorController(VendorService vendorService, VoucherPdfService pdfService, AgentRepository agentRepository) {
        this.vendorService = vendorService;
        this.pdfService = pdfService;
        this.agentRepository = agentRepository;
    }

    @GetMapping
    public String overview(Model model) {
        model.addAttribute("vendors", vendorService.getAllVendors());
        model.addAttribute("totalVendorCost", vendorService.getTotalVendorCost());
        model.addAttribute("allPurchases", vendorService.getAllPurchases());
        return "vendor/overview";
    }

    @PostMapping("/save")
    public String saveVendor(@ModelAttribute Vendor vendor, RedirectAttributes ra) {
        vendorService.saveVendor(vendor);
        ra.addFlashAttribute("success", "Vendor saved.");
        return "redirect:/vendors";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Vendor vendor = vendorService.getVendor(id);
        List<VendorLedgerEntry> entries = vendorService.getLedger(vendor);
        List<RoomPurchase> purchases = vendorService.getPurchasesByVendor(vendor);
        model.addAttribute("vendor", vendor);
        model.addAttribute("entries", entries);
        model.addAttribute("purchases", purchases);
        model.addAttribute("roomTypes", vendorService.getAllRoomTypes());
        model.addAttribute("agents", agentRepository.findAll());
        return "vendor/detail";
    }

    @PostMapping("/{id}/purchase")
    public String addPurchase(@PathVariable Long id,
                              @RequestParam String fromDate,
                              @RequestParam String toDate,
                              @RequestParam int noOfRooms,
                              @RequestParam BigDecimal costPerRoomPerNight,
                              @RequestParam(required = false) Long roomTypeId,
                              @RequestParam(required = false) String notes,
                              RedirectAttributes ra) {
        vendorService.addRoomPurchase(id,
            LocalDate.parse(fromDate), LocalDate.parse(toDate),
            noOfRooms, costPerRoomPerNight, roomTypeId, notes);
        ra.addFlashAttribute("success", "Room purchase added to inventory and ledger.");
        return "redirect:/vendors/" + id;
    }

    @PostMapping("/purchase/{purchaseId}/delete")
    public String deletePurchase(@PathVariable Long purchaseId,
                                  @RequestParam Long vendorId,
                                  RedirectAttributes ra) {
        vendorService.deleteRoomPurchase(purchaseId);
        ra.addFlashAttribute("success", "Purchase removed and ledger reversed.");
        return "redirect:/vendors/" + vendorId;
    }

    @PostMapping("/{id}/payment")
    public String recordPayment(@PathVariable Long id,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) String date,
                                @RequestParam(required = false) String notes,
                                @RequestParam(required = false) Long agentId,
                                RedirectAttributes ra) {
        LocalDate payDate = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        vendorService.recordPayment(id, amount, payDate, notes, agentId);
        ra.addFlashAttribute("success", "Payment of SAR " + amount + " recorded.");
        return "redirect:/vendors/" + id;
    }

    @PostMapping("/payment/{entryId}/delete")
    public String deletePayment(@PathVariable Long entryId,
                                @RequestParam Long vendorId,
                                RedirectAttributes ra) {
        vendorService.deletePayment(entryId);
        ra.addFlashAttribute("success", "Payment deleted and ledger reversed.");
        return "redirect:/vendors/" + vendorId;
    }

    @GetMapping("/{id}/pdf")
    public void ledgerPdf(@PathVariable Long id, HttpServletResponse response) throws Exception {
        Vendor vendor = vendorService.getVendor(id);
        Context ctx = new Context();
        ctx.setVariable("vendor", vendor);
        ctx.setVariable("entries", vendorService.getLedger(vendor));
        ctx.setVariable("purchases", vendorService.getPurchasesByVendor(vendor));
        ctx.setVariable("generatedOn", LocalDate.now());
        byte[] pdf = pdfService.renderPdf("vendor/ledger-pdf", ctx);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=vendor-" + vendor.getName() + ".pdf");
        response.getOutputStream().write(pdf);
    }
}
