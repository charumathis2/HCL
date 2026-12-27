
package com.farmersmarket.authservice.controller;

import com.farmersmarket.authservice.entity.User;
import com.farmersmarket.authservice.exception.DuplicateResourceException;
import com.farmersmarket.authservice.exception.GlobalExceptionHandler;
import com.farmersmarket.authservice.repository.UserRepository;
import com.farmersmarket.authservice.security.JwtService;
import com.farmersmarket.authservice.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void registerUserSuccessfully() throws Exception {

        User user = new User();
        user.setFullName("Test Farmer");
        user.setEmail("farmer@gmail.com");
        user.setRole("FARMER");

        when(userService.registerUser(any(User.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "fullName": "Test Farmer",
                        "email": "farmer@gmail.com",
                        "password": "password123",
                        "role": "FARMER"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email")
                        .value("farmer@gmail.com"));
    }

    @Test
    void registerWithInvalidEmailReturnsBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "fullName": "Test Farmer",
                        "email": "invalid-email",
                        "password": "password123",
                        "role": "FARMER"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerWithInvalidRoleReturnsBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "fullName": "Test Farmer",
                        "email": "farmer@gmail.com",
                        "password": "password123",
                        "role": "ADMIN"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerDuplicateEmailReturnsConflict()
            throws Exception {

        when(userService.registerUser(any(User.class)))
                .thenThrow(new DuplicateResourceException(
                        "Email already registered"
                ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "fullName": "Test Farmer",
                        "email": "farmer@gmail.com",
                        "password": "password123",
                        "role": "FARMER"
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void loginSuccessfully() throws Exception {

        User user = new User();
        user.setFullName("Test Farmer");
        user.setEmail("farmer@gmail.com");
        user.setRole("FARMER");

        when(userService.loginUser(
                "farmer@gmail.com",
                "password123"
        )).thenReturn(user);

        when(jwtService.generateToken("farmer@gmail.com"))
                .thenReturn("test-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "farmer@gmail.com",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email")
                        .value("farmer@gmail.com"));
    }

    @Test
    void loginWithInvalidEmailReturnsBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "invalid-email",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginGeneratesAccessAndRefreshTokens() throws Exception {

        User user = new User();
        user.setFullName("Test Farmer");
        user.setEmail("farmer@gmail.com");
        user.setRole("FARMER");

        when(userService.loginUser("farmer@gmail.com", "password123"))
                .thenReturn(user);
        when(jwtService.generateToken("farmer@gmail.com"))
                .thenReturn("access-token");
        when(jwtService.generateRefreshToken("farmer@gmail.com"))
                .thenReturn("refresh-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "farmer@gmail.com",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void refreshTokenSuccessfully() throws Exception {

        when(jwtService.extractEmail("valid-refresh-token"))
                .thenReturn("farmer@gmail.com");
        when(jwtService.isRefreshTokenValid(
                "valid-refresh-token", "farmer@gmail.com"))
                .thenReturn(true);
        when(jwtService.generateToken("farmer@gmail.com"))
                .thenReturn("new-access-token");

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "refreshToken": "valid-refresh-token"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"));
    }

    @Test
    void refreshTokenWithInvalidTokenReturnsUnauthorized() throws Exception {

        when(jwtService.extractEmail("invalid-refresh-token"))
                .thenReturn("farmer@gmail.com");
        when(jwtService.isRefreshTokenValid(
                "invalid-refresh-token", "farmer@gmail.com"))
                .thenReturn(false);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "refreshToken": "invalid-refresh-token"
                    }
                    """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithInvalidCredentialsReturnsUnauthorized() throws Exception {

        when(userService.loginUser("farmer@gmail.com", "wrongpassword"))
                .thenThrow(new RuntimeException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "farmer@gmail.com",
                        "password": "wrongpassword"
                    }
                    """))
                .andExpect(status().isUnauthorized());
    }


}
