package com.hotel.hms.service;

import com.hotel.hms.entity.*;
import com.hotel.hms.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class DataInitService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitService.class);

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitService(UserRepository userRepository, AgentRepository agentRepository,
                           RoomTypeRepository roomTypeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.agentRepository = agentRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initAgents();
        initRoomTypes();
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);

            User staff = new User();
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setRole(User.Role.STAFF);
            userRepository.save(staff);

            log.info("Default users created: admin/admin123, staff/staff123");
        }
    }

    private void initAgents() {
        if (agentRepository.count() == 0) {
            for (String name : new String[]{"KHALID TRVL", "ABU MUBEEN", "UMAIR ARWA"}) {
                Agent agent = new Agent();
                agent.setName(name);
                agentRepository.save(agent);
            }
            log.info("Default agents created");
        }
    }

    private void initRoomTypes() {
        if (roomTypeRepository.count() == 0) {
            // name, price, category, displayOrder, totalRooms
            Object[][] types = {
                {"Single",          new BigDecimal("150.00"), RoomType.Category.STANDARD, 1, 10},
                {"Double",          new BigDecimal("150.00"), RoomType.Category.STANDARD, 2, 10},
                {"Triple",          new BigDecimal("150.00"), RoomType.Category.STANDARD, 3, 5},
                {"Quad",            new BigDecimal("150.00"), RoomType.Category.STANDARD, 4, 5},
                {"Junior Suite",    new BigDecimal("250.00"), RoomType.Category.PREMIUM,  5, 3},
                {"Quint Suite",     new BigDecimal("350.00"), RoomType.Category.PREMIUM,  6, 2},
                {"3 Bedroom Suite", new BigDecimal("450.00"), RoomType.Category.PREMIUM,  7, 1},
            };
            for (Object[] t : types) {
                RoomType rt = new RoomType();
                rt.setName((String) t[0]);
                rt.setPricePerNight((BigDecimal) t[1]);
                rt.setCategory((RoomType.Category) t[2]);
                rt.setDisplayOrder((int) t[3]);
                rt.setTotalRooms((int) t[4]);
                roomTypeRepository.save(rt);
            }
            log.info("Default room types created");
        }
    }
}
