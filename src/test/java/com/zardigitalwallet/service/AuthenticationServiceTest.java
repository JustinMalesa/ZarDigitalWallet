package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.LoginRequest;
import com.zardigitalwallet.dto.LoginResponse;
import com.zardigitalwallet.repository.UserRepository;
import com.zardigitalwallet.security.JwtService;
import com.zardigitalwallet.user.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthenticationService authenticationService;


    @Test
    void shouldLoginSuccessfullyWithCorrectCredentials() {

        // Arrange
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Michael Test");
        user.setEmail("michael.test@example.com");
        user.setPasswordHash("hashedPassword");

        LoginRequest request = new LoginRequest();
        request.setEmail("michael.test@example.com");
        request.setPassword("Password123");

        when(userRepository.findByEmail("michael.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Password123", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("michael.test@example.com"))
                .thenReturn("mock-jwt-token");

        // Act
        LoginResponse response = authenticationService.login(request);

        // Assert
        assertEquals(1L, response.getUserId());
        assertEquals("Michael Test", response.getFullName());
        assertEquals("michael.test@example.com", response.getEmail());
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("Login successful.", response.getMessage());

        verify(userRepository).findByEmail("michael.test@example.com");
        verify(passwordEncoder).matches("Password123", "hashedPassword");
        verify(jwtService).generateToken("michael.test@example.com");
    }


    @Test
    void shouldRejectLoginWhenPasswordIsIncorrect() {

        // Arrange
        User user = new User();
        user.setEmail("michael.test@example.com");
        user.setPasswordHash("hashedPassword");

        LoginRequest request = new LoginRequest();
        request.setEmail("michael.test@example.com");
        request.setPassword("WrongPassword");

        when(userRepository.findByEmail("michael.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("WrongPassword", "hashedPassword"))
                .thenReturn(false);

        // Act and Assert
        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        assertEquals("Invalid email or password.", exception.getMessage());

        verify(jwtService, never()).generateToken(anyString());
    }


    @Test
    void shouldRejectLoginWhenEmailDoesNotExist() {

        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("Password123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        // Act and Assert
        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        assertEquals("Invalid email or password.", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void shouldNormaliseEmailBeforeLogin() {

        // Arrange
        User user = new User();
        user.setUserId(3L);
        user.setFullName("Justin Test");
        user.setEmail("justin.test@example.com");
        user.setPasswordHash("hashedPassword");

        LoginRequest request = new LoginRequest();
        request.setEmail("  Justin.Test@Example.com  ");
        request.setPassword("Password123");

        when(userRepository.findByEmail("justin.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Password123", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("justin.test@example.com"))
                .thenReturn("mock-jwt-token");

        // Act
        LoginResponse response = authenticationService.login(request);

        // Assert
        assertEquals("justin.test@example.com", response.getEmail());
        assertEquals("mock-jwt-token", response.getToken());

        verify(userRepository).findByEmail("justin.test@example.com");
        verify(passwordEncoder).matches("Password123", "hashedPassword");
        verify(jwtService).generateToken("justin.test@example.com");
    }
}