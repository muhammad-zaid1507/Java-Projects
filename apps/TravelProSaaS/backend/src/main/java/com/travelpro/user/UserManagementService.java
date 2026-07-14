package com.travelpro.user;

import com.travelpro.common.exception.BadRequestException;
import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.security.AuthPrincipal;
import com.travelpro.tenant.TenantContext;
import com.travelpro.user.dto.CreateUserRequest;
import com.travelpro.user.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Lets an OWNER/MANAGER manage their agency's own team (invite, change role, deactivate). */
@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return userRepository.findByTenantIdOrderByFullNameAsc(TenantContext.requireTenantId()).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        Long tenantId = TenantContext.requireTenantId();
        String email = req.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByTenantIdAndEmail(tenantId, email)
                || userRepository.findByEmailAndEnabledTrue(email).isPresent()) {
            throw new BadRequestException("An account with this email already exists");
        }

        User user = new User();
        user.setTenantId(tenantId);
        user.setFullName(req.fullName());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        user.setEnabled(true);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateRole(Long userId, Role role) {
        Long tenantId = TenantContext.requireTenantId();
        User user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (user.getRole() == Role.OWNER && role != Role.OWNER && isLastOwner(user, tenantId)) {
            throw new BadRequestException("Cannot change the role of the only OWNER in the agency");
        }
        user.setRole(role);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deactivate(Long userId) {
        Long tenantId = TenantContext.requireTenantId();
        User user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (isSelf(userId)) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        if (user.getRole() == Role.OWNER && isLastOwner(user, tenantId)) {
            throw new BadRequestException("Cannot deactivate the only OWNER in the agency");
        }
        user.setEnabled(false);
        userRepository.save(user);
    }

    private boolean isLastOwner(User user, Long tenantId) {
        return userRepository.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .filter(User::isEnabled)
                .filter(u -> u.getRole() == Role.OWNER)
                .count() <= 1 && user.isEnabled();
    }

    private boolean isSelf(Long userId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthPrincipal principal)) {
            return false;
        }
        return principal.userId().equals(userId);
    }
}
