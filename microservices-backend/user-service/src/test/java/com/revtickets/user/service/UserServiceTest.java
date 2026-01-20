package com.revtickets.user.service;

import com.revtickets.user.model.User;
import com.revtickets.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setPhone("1234567890");
        user.setRole(User.Role.USER);
        user.setIsBlocked(false);
    }

    @Test
    void getUserById_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // When
        User result = userService.getUserById(1L);

        // Then
        assertEquals(user, result);
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_NotFound() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> userService.getUserById(1L));
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void getUserByEmail_Success() {
        // Given
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        // When
        User result = userService.getUserByEmail("test@example.com");

        // Then
        assertEquals(user, result);
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void getAllUsers_Success() {
        // Given
        List<User> users = Arrays.asList(user);
        when(userRepository.findAll()).thenReturn(users);

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
        verify(userRepository).findAll();
    }

    @Test
    void createUser_Success() {
        // Given
        User newUser = new User();
        newUser.setEmail("new@example.com");
        newUser.setPassword("password");
        
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // When
        User result = userService.createUser(newUser);

        // Then
        assertNotNull(result);
        assertFalse(result.getIsBlocked());
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(newUser);
    }

    @Test
    void createUser_EmailExists() {
        // Given
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> userService.createUser(user));
        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    void validateUser_Success() {
        // Given
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);

        // When
        User result = userService.validateUser("test@example.com", "password");

        // Then
        assertEquals(user, result);
        verify(passwordEncoder).matches("password", "encodedPassword");
    }

    @Test
    void validateUser_InvalidCredentials() {
        // Given
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> userService.validateUser("test@example.com", "wrongPassword"));
        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void validateUser_AccountBlocked() {
        // Given
        user.setIsBlocked(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> userService.validateUser("test@example.com", "password"));
        assertEquals("Account blocked", exception.getMessage());
    }

    @Test
    void blockUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        userService.blockUser(1L);

        // Then
        assertTrue(user.getIsBlocked());
        verify(userRepository).save(user);
    }

    @Test
    void updatePassword_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        userService.updatePassword(1L, "newPassword");

        // Then
        assertEquals("newEncodedPassword", user.getPassword());
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(user);
    }
}