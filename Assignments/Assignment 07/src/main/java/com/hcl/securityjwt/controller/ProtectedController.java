package com.hcl.securityjwt.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProtectedController {

    @GetMapping("/api/public/health")
    public String publicHealth() {
        return "Application is running!";
    }

    @GetMapping("/api/student/profile")
    public String studentProfile() {
        return "Welcome, Student! You accessed a protected endpoint.";
    }

    @GetMapping("/api/admin/dashboard")
    public String adminDashboard() {
        return "Welcome, Admin! You accessed the admin dashboard.";
    }
}