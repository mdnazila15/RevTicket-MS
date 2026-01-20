package com.revtickets.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revtickets.auth.dto.AuthRequest;
import com.revtickets.auth.dto.SignupRequest;
import com.revtickets.auth.service.AuthService;
import com.revtickets.auth.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private EmailService emailService;

    @Autowired
    private ObjectMapper objectMapper;

    private AuthRequest authRequest;
    private SignupRequest signupRequest;

    @BeforeEach
    void setUp() {
        authRequest = new AuthRequest();
        authRequest.setEmail("test@example.com");
        authRequest.setPassword("password");

        signupRequest = new SignupRequest();
        signupRequest.setEmail("test@example.com");
        signupRequest.setName("Test User");
        signupRequest.setPassword("password");
    }

    @Test
    void login_Success() throws Exception {
        // Given
        Map<String, Object> response = Map.of(
            "token", "mock-token",
            "user", Map.of("id", 1L, "email", "test@example.com")
        );
        when(authService.login(any(AuthRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-token"))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.email").value("test@example.com"));
    }

    @Test
    void signup_Success() throws Exception {
        // Given
        Map<String, Object> response = Map.of(
            "token", "mock-token",
            "user", Map.of("id", 1L, "email", "test@example.com")
        );
        when(authService.signup(any(SignupRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-token"));
    }

    @Test
    void validateToken_Success() throws Exception {
        // Given
        when(authService.validateToken(anyString())).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                .param("token", "valid-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void googleLogin_Success() throws Exception {
        // Given
        Map<String, Object> response = Map.of(
            "token", "mock-token",
            "user", Map.of("id", 1L, "email", "test@example.com")
        );
        when(authService.googleLogin(anyString())).thenReturn(response);

        Map<String, String> request = Map.of("token", "google-token");

        // When & Then
        mockMvc.perform(post("/api/auth/google")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-token"));
    }
}