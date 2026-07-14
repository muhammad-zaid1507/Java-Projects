package com.hotel.hms.controller;

import com.hotel.hms.entity.Booking;
import com.hotel.hms.entity.RoomType;
import com.hotel.hms.repository.BookingRepository;
import com.hotel.hms.repository.RoomTypeRepository;
import com.hotel.hms.service.VendorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final RoomTypeRepository roomTypeRepository;
    private final BookingRepository bookingRepository;
    private final VendorService vendorService;

    public InventoryController(RoomTypeRepository roomTypeRepository,
                                BookingRepository bookingRepository,
                                VendorService vendorService) {
        this.roomTypeRepository = roomTypeRepository;
        this.bookingRepository = bookingRepository;
        this.vendorService = vendorService;
    }

    @GetMapping
    public String inventory(Model model,
                            @RequestParam(required = false) Integer year,
                            @RequestParam(required = false) Integer month) {
        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        LocalDate today = LocalDate.now();
        LocalDate start = LocalDate.of(year, month, 1);
        int daysInMonth = start.lengthOfMonth();
        LocalDate end = start.withDayOfMonth(daysInMonth);

        List<RoomType> allTypes = roomTypeRepository.findAllByOrderByDisplayOrderAsc();

        // Standard types (Single/Double/Triple/Quad) → all share the Quad physical pool
        List<RoomType> standardTypes = allTypes.stream()
            .filter(rt -> rt.getCategory() == RoomType.Category.STANDARD)
            .toList();

        // Quad pool capacity = the "Quad" type's totalRooms (physical rooms)
        int quadTotalRooms = standardTypes.stream()
            .filter(rt -> rt.getName().equalsIgnoreCase("Quad"))
            .mapToInt(RoomType::getTotalRooms)
            .findFirst()
            .orElseGet(() -> standardTypes.stream().mapToInt(RoomType::getTotalRooms).max().orElse(0));

        // Suite types (each PREMIUM type has its own pool)
        List<RoomType> suiteTypes = allTypes.stream()
            .filter(rt -> rt.getCategory() == RoomType.Category.PREMIUM)
            .toList();
        int suiteTotalRooms = suiteTypes.stream().mapToInt(RoomType::getTotalRooms).sum();

        // Monthly bookings (confirmed only)
        List<Booking> monthBookings = bookingRepository.findBookingsInRange(start, end).stream()
            .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
            .toList();

        Set<Long> standardIds = new HashSet<>();
        for (RoomType rt : standardTypes) standardIds.add(rt.getId());

        // quad pool booked per day (all standard type bookings)
        int[] quadBooked  = new int[daysInMonth + 1];
        int[] suiteBooked = new int[daysInMonth + 1];
        // per-suite-type booked per day: suiteTypeId → int[]
        Map<Long, int[]> suiteTypeBooked = new LinkedHashMap<>();
        for (RoomType st : suiteTypes) suiteTypeBooked.put(st.getId(), new int[daysInMonth + 1]);

        for (Booking b : monthBookings) {
            Long rtId = b.getRoomType().getId();
            for (int d = 1; d <= daysInMonth; d++) {
                LocalDate day = start.withDayOfMonth(d);
                if (!day.isBefore(b.getCheckIn()) && day.isBefore(b.getCheckOut())) {
                    if (standardIds.contains(rtId)) {
                        quadBooked[d] += b.getNoOfRooms();
                    } else {
                        suiteBooked[d] += b.getNoOfRooms();
                        int[] perType = suiteTypeBooked.get(rtId);
                        if (perType != null) perType[d] += b.getNoOfRooms();
                    }
                }
            }
        }

        // Extra rooms purchased from vendors per day — split by category
        int[] extraStandard = vendorService.extraStandardRoomsPerDay(start, daysInMonth);
        int[] extraSuite    = vendorService.extraSuiteRoomsPerDay(start, daysInMonth);
        int[] extraRooms    = new int[daysInMonth + 1];
        for (int d = 1; d <= daysInMonth; d++) extraRooms[d] = extraStandard[d] + extraSuite[d];

        int[] quadAvail  = new int[daysInMonth + 1];
        int[] suiteAvail = new int[daysInMonth + 1];
        int[] totalAvail = new int[daysInMonth + 1];
        int totalRooms = quadTotalRooms + suiteTotalRooms;
        for (int d = 1; d <= daysInMonth; d++) {
            quadAvail[d]  = quadTotalRooms + extraStandard[d] - quadBooked[d];
            suiteAvail[d] = suiteTotalRooms + extraSuite[d] - suiteBooked[d];
            totalAvail[d] = totalRooms + extraRooms[d] - quadBooked[d] - suiteBooked[d];
        }

        // Today's totals
        int todayQuadBooked  = quadBooked[today.getMonthValue() == month && today.getYear() == year ? today.getDayOfMonth() : 0];
        int todaySuiteBooked = suiteBooked[today.getMonthValue() == month && today.getYear() == year ? today.getDayOfMonth() : 0];

        // Day-of-week labels for each date (shown as "ISLAMIC CALANDER" row in spreadsheet)
        String[] weekdayLabels = new String[daysInMonth + 1];
        for (int d = 1; d <= daysInMonth; d++) {
            weekdayLabels[d] = start.withDayOfMonth(d)
                .getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH)
                .toUpperCase();
        }

        // Extra vendor suite rooms per suite type per day
        Map<Long, int[]> suiteTypeExtra = new LinkedHashMap<>();
        for (RoomType st : suiteTypes) suiteTypeExtra.put(st.getId(), new int[daysInMonth + 1]);
        {
            LocalDate monthEnd = start.withDayOfMonth(daysInMonth).plusDays(1);
            vendorService.getAllPurchases().stream()
                .filter(rp -> rp.getRoomType() != null &&
                              rp.getRoomType().getCategory() == RoomType.Category.PREMIUM)
                .forEach(rp -> {
                    int[] arr = suiteTypeExtra.get(rp.getRoomType().getId());
                    if (arr != null) {
                        for (int d = 1; d <= daysInMonth; d++) {
                            if (rp.coversDate(start.withDayOfMonth(d))) arr[d] += rp.getNoOfRooms();
                        }
                    }
                });
        }

        // Per-suite-type data for detail rows
        List<Map<String, Object>> suiteRows = new ArrayList<>();
        for (RoomType st : suiteTypes) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", st.getName());
            row.put("totalRooms", st.getTotalRooms());
            int[] booked = suiteTypeBooked.get(st.getId());
            int[] extra  = suiteTypeExtra.get(st.getId());
            int[] avail = new int[daysInMonth + 1];
            for (int d = 1; d <= daysInMonth; d++) avail[d] = st.getTotalRooms() + extra[d] - booked[d];
            row.put("booked", booked);
            row.put("avail", avail);
            suiteRows.add(row);
        }

        model.addAttribute("year", year);
        model.addAttribute("month", month);
        model.addAttribute("monthName", Month.of(month).getDisplayName(
            java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH));
        model.addAttribute("daysInMonth", daysInMonth);
        model.addAttribute("today", today);
        model.addAttribute("quadTotalRooms", quadTotalRooms);
        model.addAttribute("suiteTotalRooms", suiteTotalRooms);
        model.addAttribute("totalRooms", totalRooms);
        model.addAttribute("quadBooked", quadBooked);
        model.addAttribute("quadAvail", quadAvail);
        model.addAttribute("suiteBooked", suiteBooked);
        model.addAttribute("suiteAvail", suiteAvail);
        model.addAttribute("suiteRows", suiteRows);
        model.addAttribute("totalAvail", totalAvail);
        model.addAttribute("weekdayLabels", weekdayLabels);
        model.addAttribute("todayQuadBooked", todayQuadBooked);
        model.addAttribute("todaySuiteBooked", todaySuiteBooked);
        model.addAttribute("extraRooms", extraRooms);
        model.addAttribute("extraStandard", extraStandard);
        return "inventory/index";
    }
}
