package com.hotel.hms.controller;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import com.hotel.hms.service.BookingService;
import com.hotel.hms.service.VoucherPdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/ledger")
public class LedgerController {

    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final BookingService bookingService;
    private final VoucherPdfService voucherPdfService;

    public LedgerController(AgentRepository agentRepository, CustomerRepository customerRepository,
                            LedgerEntryRepository ledgerEntryRepository, BookingService bookingService,
                            VoucherPdfService voucherPdfService) {
        this.agentRepository = agentRepository;
        this.customerRepository = customerRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.bookingService = bookingService;
        this.voucherPdfService = voucherPdfService;
    }

    @GetMapping
    public String agentOverview(Model model) {
        List<Agent> agents = agentRepository.findAll();
        Map<Long, BigDecimal> agentBalances = new LinkedHashMap<>();
        for (Agent agent : agents) {
            BigDecimal balance = ledgerEntryRepository.calculateAgentBalance(agent);
            agentBalances.put(agent.getId(), balance);
        }
        model.addAttribute("agents", agents);
        model.addAttribute("agentBalances", agentBalances);
        return "ledger/overview";
    }

    @GetMapping("/agent/{agentId}")
    public String agentLedger(@PathVariable Long agentId, Model model) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        List<Customer> customers = customerRepository.findByAgentOrderByNameAsc(agent);
        BigDecimal agentTotal = ledgerEntryRepository.calculateAgentBalance(agent);
        model.addAttribute("agent", agent);
        model.addAttribute("customers", customers);
        model.addAttribute("agentTotal", agentTotal);
        return "ledger/agent";
    }

    @GetMapping("/customer/{customerId}")
    public String customerLedger(@PathVariable Long customerId, Model model) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerOrderByEntryDateAscIdAsc(customer);
        model.addAttribute("customer", customer);
        model.addAttribute("entries", entries);
        return "ledger/customer";
    }

    @GetMapping("/entry/{entryId}/receipt.pdf")
    public ResponseEntity<byte[]> receiptPdf(@PathVariable Long entryId) {
        LedgerEntry entry = ledgerEntryRepository.findById(entryId).orElseThrow();
        try {
            byte[] pdf = voucherPdfService.generateReceipt(entry);
            String filename = "receipt-" + entryId + ".pdf";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
        } catch (Exception e) {
            throw new RuntimeException("Receipt PDF failed: " + e.getMessage(), e);
        }
    }

    @GetMapping("/customer/{customerId}/statement.pdf")
    public ResponseEntity<byte[]> statementPdf(@PathVariable Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerOrderByEntryDateAscIdAsc(customer);
        try {
            byte[] pdf = voucherPdfService.generateStatement(customer, entries);
            String filename = "statement-" + customer.getName().replaceAll("\\s+", "_") + ".pdf";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
        } catch (Exception e) {
            throw new RuntimeException("Statement PDF failed: " + e.getMessage(), e);
        }
    }

    @PostMapping("/customer/{customerId}/payment")
    public String recordPayment(@PathVariable Long customerId,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) String date,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes ra) {
        LocalDate payDate = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        bookingService.recordPayment(customerId, amount, payDate, notes);
        ra.addFlashAttribute("success", "Payment of SAR " + amount + " recorded.");
        return "redirect:/ledger/customer/" + customerId;
    }
}
