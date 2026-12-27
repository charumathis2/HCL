
package com.farmersmarket.authservice.controller;

import com.farmersmarket.authservice.dto.UserProfileResponse;
import com.farmersmarket.authservice.dto.RefreshTokenRequest;
import com.farmersmarket.authservice.dto.RefreshTokenResponse;
import com.farmersmarket.authservice.security.JwtService;
import com.farmersmarket.authservice.dto.RegisterRequest;
import com.farmersmarket.authservice.dto.RegisterResponse;
import com.farmersmarket.authservice.dto.LoginRequest;
import com.farmersmarket.authservice.dto.LoginResponse;
import com.farmersmarket.authservice.entity.User;
import com.farmersmarket.authservice.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request) {

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());

        User savedUser = userService.registerUser(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                "Registration successful"
        );
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        User user = userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        String accessToken =
                jwtService.generateToken(user.getEmail());

        String refreshToken =
                jwtService.generateRefreshToken(user.getEmail());

        return new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                "Login successful",
                accessToken,
                refreshToken
        );
    }

    @PostMapping("/refresh")
    public RefreshTokenResponse refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        String refreshToken = request.getRefreshToken();

        String email = jwtService.extractEmail(refreshToken);

        if (!jwtService.isRefreshTokenValid(refreshToken, email)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired refresh token"
            );
        }

        userService.findByEmail(email);

        String newAccessToken = jwtService.generateToken(email);

        return new RefreshTokenResponse(
                newAccessToken,
                "Access token refreshed successfully"
        );
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(
            Authentication authentication) {

        User user = userService.findByEmail(authentication.getName());

        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone()
        );
    }

    @GetMapping("/profile")
    public String getProfile(Authentication authentication) {
        return "Welcome " + authentication.getName()
                + "! You are authenticated using JWT.";
    }

    @GetMapping("/farmer/dashboard")
    @PreAuthorize("hasRole('FARMER')")
    public String farmerDashboard() {
        return "Welcome Farmer! You can access the farmer dashboard.";
    }

    @GetMapping("/buyer/dashboard")
    @PreAuthorize("hasRole('BUYER')")
    public String buyerDashboard() {
        return "Welcome Buyer! You can access the buyer dashboard.";
    }
}
