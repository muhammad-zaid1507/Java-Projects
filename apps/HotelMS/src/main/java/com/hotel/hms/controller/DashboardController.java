package com.hotel.hms.controller;

import com.hotel.hms.entity.Booking;
import com.hotel.hms.repository.*;
import com.hotel.hms.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    private final BookingService bookingService;
    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;

    public DashboardController(BookingService bookingService, CustomerRepository customerRepository,
                               AgentRepository agentRepository) {
        this.bookingService = bookingService;
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now();
        List<Booking> occupiedToday = bookingService.findOccupiedOnDate(today);
        int roomsOccupied = occupiedToday.stream().mapToInt(Booking::getNoOfRooms).sum();
        long totalCustomers = customerRepository.count();
        long totalAgents = agentRepository.count();
        List<Booking> recentBookings = bookingService.getAllBookings().stream().limit(10).toList();
        long checkInsToday = bookingService.findCheckInsOnDate(today).size();
        long checkOutsToday = bookingService.findCheckOutsOnDate(today).size();
        BigDecimal revenueThisMonth = bookingService.revenueThisMonth();
        BigDecimal totalOutstanding = customerRepository.totalOutstandingBalance();
        model.addAttribute("today", today);
        model.addAttribute("roomsOccupied", roomsOccupied);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalAgents", totalAgents);
        model.addAttribute("recentBookings", recentBookings);
        model.addAttribute("occupiedToday", occupiedToday);
        model.addAttribute("checkInsToday", checkInsToday);
        model.addAttribute("checkOutsToday", checkOutsToday);
        model.addAttribute("revenueThisMonth", revenueThisMonth);
        model.addAttribute("totalOutstanding", totalOutstanding != null ? totalOutstanding : BigDecimal.ZERO);
        return "dashboard";
    }
}
