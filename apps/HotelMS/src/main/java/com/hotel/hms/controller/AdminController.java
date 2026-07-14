package com.hotel.hms.controller;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final CustomerRepository customerRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final BookingRepository bookingRepository;
    private final GulnarLedgerEntryRepository gulnarLedgerEntryRepository;
    private final VendorLedgerEntryRepository vendorLedgerEntryRepository;
    private final RoomPurchaseRepository roomPurchaseRepository;
    private final VendorRepository vendorRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, AgentRepository agentRepository,
                           RoomTypeRepository roomTypeRepository, CustomerRepository customerRepository,
                           LedgerEntryRepository ledgerEntryRepository, BookingRepository bookingRepository,
                           GulnarLedgerEntryRepository gulnarLedgerEntryRepository,
                           VendorLedgerEntryRepository vendorLedgerEntryRepository,
                           RoomPurchaseRepository roomPurchaseRepository,
                           VendorRepository vendorRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.agentRepository = agentRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.customerRepository = customerRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.bookingRepository = bookingRepository;
        this.gulnarLedgerEntryRepository = gulnarLedgerEntryRepository;
        this.vendorLedgerEntryRepository = vendorLedgerEntryRepository;
        this.roomPurchaseRepository = roomPurchaseRepository;
        this.vendorRepository = vendorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Value("${gulnar.room.cost:362}")
    private java.math.BigDecimal gulnarRoomCost;

    @GetMapping
    public String admin(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByDisplayOrderAsc());
        model.addAttribute("gulnarRoomCost", gulnarRoomCost);
        return "admin/settings";
    }

    @PostMapping("/gulnar-cost/save")
    public String saveGulnarCost(@RequestParam java.math.BigDecimal gulnarRoomCost,
                                  RedirectAttributes ra) {
        try {
            java.nio.file.Path propsPath = java.nio.file.Paths.get("src/main/resources/application.properties");
            String content = java.nio.file.Files.readString(propsPath);
            content = content.replaceAll("(?m)^gulnar\\.room\\.cost=.*$", "gulnar.room.cost=" + gulnarRoomCost.toPlainString());
            java.nio.file.Files.writeString(propsPath, content);
            ra.addFlashAttribute("success", "Gulnar room cost updated to SAR " + gulnarRoomCost + ". Restart app to apply.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Could not save: " + e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user,
                           @RequestParam String rawPassword,
                           RedirectAttributes ra) {
        if (!rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        } else if (user.getId() != null) {
            user.setPassword(userRepository.findById(user.getId()).orElseThrow().getPassword());
        }
        userRepository.save(user);
        ra.addFlashAttribute("success", "User saved.");
        return "redirect:/admin";
    }

    @PostMapping("/agents/save")
    public String saveAgent(@ModelAttribute Agent agent, RedirectAttributes ra) {
        agentRepository.save(agent);
        ra.addFlashAttribute("success", "Agent saved.");
        return "redirect:/admin";
    }

    @PostMapping("/reset-data")
    @Transactional
    public String resetData(RedirectAttributes ra) {
        vendorLedgerEntryRepository.deleteAll();
        roomPurchaseRepository.deleteAll();
        gulnarLedgerEntryRepository.deleteAll();
        ledgerEntryRepository.deleteAll();
        bookingRepository.deleteAll();
        customerRepository.deleteAll();
        agentRepository.findAll().forEach(a -> {
            a.setGulnarBalance(java.math.BigDecimal.ZERO);
            agentRepository.save(a);
        });
        vendorRepository.findAll().forEach(v -> {
            v.setBalance(java.math.BigDecimal.ZERO);
            vendorRepository.save(v);
        });
        ra.addFlashAttribute("success", "All test data cleared. Agents, vendors, room types and users were kept.");
        return "redirect:/admin";
    }

    @PostMapping("/roomtypes/save")
    public String saveRoomType(@ModelAttribute RoomType roomType, RedirectAttributes ra) {
        roomTypeRepository.save(roomType);
        ra.addFlashAttribute("success", "Room type saved.");
        return "redirect:/admin";
    }
}
