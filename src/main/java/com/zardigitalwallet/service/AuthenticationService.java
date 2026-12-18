package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.LoginRequest;
import com.zardigitalwallet.dto.LoginResponse;
import com.zardigitalwallet.repository.UserRepository;
import com.zardigitalwallet.security.JwtService;
import com.zardigitalwallet.user.User;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        // 1. Normalise the email address
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // 2. Find the customer using their email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password."
                        )
                );

        // 3. Verify the submitted password against the stored hash
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        // 4. Generate a JWT after successful authentication
        String token = jwtService.generateToken(user.getEmail());

        // 5. Return the login response
        return new LoginResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                token,
                "Login successful."
        );
    }
}