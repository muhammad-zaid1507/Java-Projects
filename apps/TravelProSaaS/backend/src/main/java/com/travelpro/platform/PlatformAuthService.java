package com.travelpro.platform;

import com.travelpro.common.exception.BadRequestException;
import com.travelpro.platform.dto.PlatformAuthResponse;
import com.travelpro.platform.dto.PlatformLoginRequest;
import com.travelpro.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformAuthService {

    private final PlatformAdminRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public PlatformAuthService(PlatformAdminRepository repository, PasswordEncoder passwordEncoder,
                               JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public PlatformAuthResponse login(PlatformLoginRequest req) {
        PlatformAdmin admin = repository.findByEmailAndEnabledTrue(req.email().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), admin.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }
        String token = jwtService.generatePlatformToken(admin.getId(), admin.getEmail());
        return new PlatformAuthResponse(token, admin.getId(), admin.getFullName(), admin.getEmail());
    }
}
