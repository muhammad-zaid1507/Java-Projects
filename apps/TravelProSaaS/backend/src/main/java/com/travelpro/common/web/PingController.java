package com.travelpro.common.web;

import com.travelpro.security.AuthPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PingController {

    /** Public liveness check. */
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return Map.of("status", "ok", "service", "travelpro");
    }

    /** Returns the identity extracted from the current JWT. */
    @GetMapping("/me")
    public AuthPrincipal me(@AuthenticationPrincipal AuthPrincipal principal) {
        return principal;
    }
}
