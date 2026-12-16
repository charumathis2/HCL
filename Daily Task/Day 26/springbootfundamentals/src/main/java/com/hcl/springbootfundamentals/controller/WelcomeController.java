
package com.hcl.springbootfundamentals.controller;

import com.hcl.springbootfundamentals.config.AppProperties;
import com.hcl.springbootfundamentals.service.WelcomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

    private final WelcomeService welcomeService;
    private final AppProperties appProperties;

    public WelcomeController(
            WelcomeService welcomeService,
            AppProperties appProperties) {
        this.welcomeService = welcomeService;
        this.appProperties = appProperties;
    }

    @GetMapping("/welcome")
    public String welcome() {
        return welcomeService.getWelcomeMessage();
    }

    @GetMapping("/settings")
    public AppProperties settings() {
        return appProperties;
    }
}
