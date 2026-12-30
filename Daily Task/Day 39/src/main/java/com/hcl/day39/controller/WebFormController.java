package com.hcl.day39.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Stateful cookie-authenticated endpoint under the CSRF-enabled web SecurityFilterChain.
 */
@RestController
@RequestMapping("/web")
public class WebFormController {

    @PostMapping("/action")
    public Map<String, String> submitAction(Authentication authentication) {
        return Map.of(
                "status", "accepted",
                "user", authentication.getName()
        );
    }
}
