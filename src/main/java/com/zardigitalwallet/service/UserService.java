package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.RegisterRequest;
import com.zardigitalwallet.dto.RegisterResponse;
import com.zardigitalwallet.ledger.LedgerAccount;
import com.zardigitalwallet.ledger.LedgerAccountType;
import com.zardigitalwallet.repository.LedgerAccountRepository;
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
    private final LedgerAccountRepository ledgerAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            LedgerAccountRepository ledgerAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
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

        Wallet savedWallet = walletRepository.save(wallet);

        // 6. Create a ledger account for the customer's wallet
        LedgerAccount ledgerAccount = new LedgerAccount();

        ledgerAccount.setAccountCode(
                "WALLET_" + savedWallet.getWalletId()
        );
        ledgerAccount.setAccountName(
                "Customer Wallet Account - " + savedWallet.getWalletId()
        );
        ledgerAccount.setAccountType(
                LedgerAccountType.CUSTOMER_WALLET
        );
        ledgerAccount.setWallet(savedWallet);

        ledgerAccountRepository.save(ledgerAccount);

        // 7. Return safe registration details
        return new RegisterResponse(
                savedUser.getUserId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                "Account registered successfully."
        );
    }
}
