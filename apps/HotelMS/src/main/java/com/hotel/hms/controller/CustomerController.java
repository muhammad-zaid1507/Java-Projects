package com.hotel.hms.controller;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import com.hotel.hms.service.BookingService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final GulnarLedgerEntryRepository gulnarLedgerEntryRepository;
    private final BookingService bookingService;

    @PersistenceContext
    private EntityManager em;

    public CustomerController(CustomerRepository customerRepository, AgentRepository agentRepository,
                              LedgerEntryRepository ledgerEntryRepository,
                              GulnarLedgerEntryRepository gulnarLedgerEntryRepository,
                              BookingService bookingService) {
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.gulnarLedgerEntryRepository = gulnarLedgerEntryRepository;
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(Model model, @RequestParam(required = false) Long agentId) {
        List<Customer> customers;
        if (agentId != null) {
            Agent agent = agentRepository.findById(agentId).orElseThrow();
            customers = customerRepository.findByAgentOrderByNameAsc(agent);
        } else {
            customers = customerRepository.findAll();
        }
        model.addAttribute("customers", customers);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("selectedAgentId", agentId);
        return "customers/list";
    }

    @GetMapping("/new")
    public String newForm(Model model, @RequestParam(required = false) Long agentId) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("selectedAgentId", agentId);
        return "customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Customer customer = customerRepository.findById(id).orElseThrow();
        model.addAttribute("customer", customer);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("selectedAgentId", customer.getAgent().getId());
        model.addAttribute("agentLocked", !customer.getBookings().isEmpty());
        return "customers/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Customer customer,
                       @RequestParam Long agentId,
                       RedirectAttributes ra) {
        Agent agent = agentRepository.findById(agentId).orElseThrow();
        customer.setAgent(agent);
        customerRepository.save(customer);
        ra.addFlashAttribute("success", "Customer saved.");
        return "redirect:/customers?agentId=" + agentId;
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Customer customer = customerRepository.findById(id).orElseThrow();
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerOrderByEntryDateAscIdAsc(customer);
        List<Booking> bookings = customer.getBookings();
        model.addAttribute("customer", customer);
        model.addAttribute("entries", entries);
        model.addAttribute("bookings", bookings);
        return "customers/view";
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Customer customer = customerRepository.findById(id).orElseThrow();
        Long agentId = customer.getAgent().getId();

        // Null out Gulnar ledger booking FKs for this customer's bookings
        // so the gulnar_ledger_entries FK doesn't block cascaded booking deletes
        for (Booking booking : customer.getBookings()) {
            List<GulnarLedgerEntry> gulnarEntries = gulnarLedgerEntryRepository.findByBookingId(booking.getId());
            for (GulnarLedgerEntry g : gulnarEntries) {
                g.setBooking(null);
                gulnarLedgerEntryRepository.save(g);
            }
        }
        em.flush();

        ledgerEntryRepository.deleteAll(ledgerEntryRepository.findByCustomerOrderByEntryDateAscIdAsc(customer));
        customerRepository.delete(customer);
        ra.addFlashAttribute("success", "Customer deleted.");
        return "redirect:/customers?agentId=" + agentId;
    }

    @PostMapping("/{id}/payment")
    public String recordPayment(@PathVariable Long id,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) String date,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes ra) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            ra.addFlashAttribute("error", "Payment amount must be greater than zero.");
            return "redirect:/customers/" + id;
        }
        LocalDate payDate = (date != null && !date.isBlank()) ? LocalDate.parse(date) : LocalDate.now();
        bookingService.recordPayment(id, amount, payDate, notes);
        ra.addFlashAttribute("success", "Payment recorded.");
        return "redirect:/customers/" + id;
    }
}
