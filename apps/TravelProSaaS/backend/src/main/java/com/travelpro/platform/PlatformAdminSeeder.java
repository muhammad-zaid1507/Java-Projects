package com.travelpro.platform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first platform administrator on boot if none exists yet, so there is
 * always a way to sign in to the admin console without a manual SQL insert. Override
 * the seeded credentials via PLATFORM_ADMIN_EMAIL / PLATFORM_ADMIN_PASSWORD.
 */
@Component
public class PlatformAdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlatformAdminSeeder.class);

    private final PlatformAdminRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultEmail;
    private final String defaultPassword;

    public PlatformAdminSeeder(PlatformAdminRepository repository,
                               PasswordEncoder passwordEncoder,
                               @Value("${travelpro.platform-admin.email:admin@travelpro.local}") String defaultEmail,
                               @Value("${travelpro.platform-admin.password:ChangeMe123!}") String defaultPassword) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.defaultEmail = defaultEmail;
        this.defaultPassword = defaultPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        PlatformAdmin admin = new PlatformAdmin();
        admin.setFullName("Platform Administrator");
        admin.setEmail(defaultEmail);
        admin.setPasswordHash(passwordEncoder.encode(defaultPassword));
        admin.setEnabled(true);
        repository.save(admin);

        log.warn("=================================================================");
        log.warn(" Seeded the first PLATFORM ADMIN account:");
        log.warn("   email:    {}", defaultEmail);
        log.warn("   password: {}", defaultPassword);
        log.warn(" Change this password after first login. Override via");
        log.warn(" PLATFORM_ADMIN_EMAIL / PLATFORM_ADMIN_PASSWORD env vars.");
        log.warn("=================================================================");
    }
}
