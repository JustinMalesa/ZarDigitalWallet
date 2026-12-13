package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.RegisterRequest;
import com.zardigitalwallet.dto.RegisterResponse;
import com.zardigitalwallet.repository.UserRepository;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.user.User;
import com.zardigitalwallet.wallet.Wallet;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       WalletRepository walletRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {

        // 1. Check whether the email is already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        // 2. Create a new user
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // 3. Hash the password before saving
        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        user.setPasswordHash(hashedPassword);

        // 4. Save the user
        User savedUser = userRepository.save(user);

        // 5. Create a wallet for the new user
        Wallet wallet = new Wallet();

        wallet.setUser(savedUser);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("ZAR");

        // 6. Save the wallet
        walletRepository.save(wallet);

        // 7. Return safe registration details
        return new RegisterResponse(
                savedUser.getUserId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                "Account registered successfully."
        );
    }
}