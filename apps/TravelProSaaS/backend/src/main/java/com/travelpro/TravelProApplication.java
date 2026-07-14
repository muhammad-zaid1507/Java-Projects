package com.travelpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * TravelPro — multi-tenant travel agency management system.
 * One deployment serves many agencies (tenants); every row is scoped by tenant_id.
 *
 * We authenticate via JWT (see security package), so Spring Boot's default in-memory
 * user auto-config is excluded — otherwise it logs a misleading generated password.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableJpaAuditing
public class TravelProApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelProApplication.class, args);
    }
}
