package com.revtickets.auth.service;

import com.revtickets.auth.client.UserServiceClient;
import com.revtickets.auth.config.JwtTokenUtil;
import com.revtickets.auth.dto.AuthRequest;
import com.revtickets.auth.dto.SignupRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private AuthService authService;

    private AuthRequest authRequest;
    private SignupRequest signupRequest;
    private Map<String, Object> mockUser;

    @BeforeEach
    void setUp() {
        authRequest = new AuthRequest();
        authRequest.setEmail("test@example.com");
        authRequest.setPassword("password");

        signupRequest = new SignupRequest();
        signupRequest.setEmail("test@example.com");
        signupRequest.setName("Test User");
        signupRequest.setPassword("password");

        mockUser = Map.of(
            "id", 1L,
            "email", "test@example.com",
            "role", "USER"
        );
    }

    @Test
    void login_Success() {
        // Given
        when(userServiceClient.validateUser(any())).thenReturn(mockUser);
        when(jwtTokenUtil.generateToken(anyString(), anyString())).thenReturn("mock-token");

        // When
        Map<String, Object> result = authService.login(authRequest);

        // Then
        assertNotNull(result);
        assertEquals("mock-token", result.get("token"));
        assertEquals(mockUser, result.get("user"));
        verify(userServiceClient).validateUser(any());
        verify(jwtTokenUtil).generateToken("test@example.com", "USER");
    }

    @Test
    void login_InvalidCredentials() {
        // Given
        when(userServiceClient.validateUser(any())).thenReturn(null);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(authRequest));
        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void signup_Success() {
        // Given
        when(userServiceClient.createUser(any())).thenReturn(mockUser);
        when(jwtTokenUtil.generateToken(anyString(), anyString())).thenReturn("mock-token");

        // When
        Map<String, Object> result = authService.signup(signupRequest);

        // Then
        assertNotNull(result);
        assertEquals("mock-token", result.get("token"));
        assertEquals(mockUser, result.get("user"));
        verify(userServiceClient).createUser(signupRequest);
    }

    @Test
    void validateToken_Success() {
        // Given
        when(jwtTokenUtil.validateToken("valid-token")).thenReturn(true);

        // When
        boolean result = authService.validateToken("valid-token");

        // Then
        assertTrue(result);
        verify(jwtTokenUtil).validateToken("valid-token");
    }

    @Test
    void resetPassword_Success() {
        // Given
        when(userServiceClient.getUserByEmail("test@example.com")).thenReturn(mockUser);

        // When & Then
        assertDoesNotThrow(() -> authService.resetPassword("test@example.com", "newPassword"));
        verify(userServiceClient).getUserByEmail("test@example.com");
        verify(userServiceClient).updateUserPassword(eq(1L), any());
    }

    @Test
    void resetPassword_UserNotFound() {
        // Given
        when(userServiceClient.getUserByEmail("test@example.com")).thenReturn(null);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> authService.resetPassword("test@example.com", "newPassword"));
        assertTrue(exception.getMessage().contains("Failed to reset password"));
    }
}