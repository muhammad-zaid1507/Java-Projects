package com.travelpro.auth;

import com.travelpro.auth.dto.AuthResponse;
import com.travelpro.auth.dto.LoginRequest;
import com.travelpro.auth.dto.RegisterRequest;
import com.travelpro.common.exception.BadRequestException;
import com.travelpro.security.JwtService;
import com.travelpro.tenant.Tenant;
import com.travelpro.tenant.TenantContext;
import com.travelpro.tenant.TenantRepository;
import com.travelpro.user.Role;
import com.travelpro.user.User;
import com.travelpro.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;

@Service
public class AuthService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(TenantRepository tenantRepository, UserRepository userRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Creates a new agency and its first OWNER, then returns a signed-in token. */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.findByEmailAndEnabledTrue(req.email()).isPresent()) {
            throw new BadRequestException("An account with this email already exists");
        }

        Tenant tenant = new Tenant();
        tenant.setName(req.agencyName());
        tenant.setSlug(uniqueSlug(req.agencyName()));
        tenant.setContactEmail(req.email());
        tenant.setBaseCurrency(normalizeCurrency(req.baseCurrency()));
        tenant.setStatus(Tenant.TenantStatus.ACTIVE);
        tenant = tenantRepository.save(tenant);

        // The tenant row has no tenant_id itself; users do, so bind the context now.
        TenantContext.setTenantId(tenant.getId());

        User owner = new User();
        owner.setTenantId(tenant.getId());
        owner.setFullName(req.ownerFullName());
        owner.setEmail(req.email().toLowerCase(Locale.ROOT));
        owner.setPasswordHash(passwordEncoder.encode(req.password()));
        owner.setRole(Role.OWNER);
        owner.setEnabled(true);
        owner = userRepository.save(owner);

        return toResponse(owner, tenant);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailAndEnabledTrue(req.email().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }

        Tenant tenant = tenantRepository.findById(user.getTenantId())
                .orElseThrow(() -> new BadRequestException("Agency not found"));
        if (tenant.getStatus() == Tenant.TenantStatus.SUSPENDED) {
            throw new BadRequestException("This agency account is suspended");
        }

        return toResponse(user, tenant);
    }

    private AuthResponse toResponse(User user, Tenant tenant) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(
                token, user.getId(), user.getFullName(), user.getEmail(),
                user.getRole().name(), tenant.getId(), tenant.getName(), tenant.getBaseCurrency());
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return "USD";
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }

    private String uniqueSlug(String agencyName) {
        String base = Normalizer.normalize(agencyName, Normalizer.Form.NFKD)
                .replaceAll("[^\\p{Alnum}]+", "-")
                .replaceAll("(^-|-$)", "")
                .toLowerCase(Locale.ROOT);
        if (base.isBlank()) {
            base = "agency";
        }
        String slug = base;
        int i = 2;
        while (tenantRepository.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }
        return slug;
    }
}
