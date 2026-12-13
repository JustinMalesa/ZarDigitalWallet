package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.LoginRequest;
import com.zardigitalwallet.dto.LoginResponse;
import com.zardigitalwallet.repository.UserRepository;
import com.zardigitalwallet.security.JwtService;
import com.zardigitalwallet.user.User;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

        // 1. Find the customer using their email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password."
                        )
                );

        // 2. Verify the submitted password against the stored hash
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        // 3. Generate a JWT after successful authentication
        String token = jwtService.generateToken(user.getEmail());

        // 4. Return the login response
        return new LoginResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                token,
                "Login successful."
        );
    }
}
