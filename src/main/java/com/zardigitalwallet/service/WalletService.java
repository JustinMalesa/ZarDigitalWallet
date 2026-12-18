package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.WalletResponse;
import com.zardigitalwallet.exception.ResourceNotFoundException;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.wallet.Wallet;

import org.springframework.stereotype.Service;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public WalletResponse getWalletBalance(String email) {

        Wallet wallet = walletRepository.findByUserEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found."));

        return new WalletResponse(
                wallet.getWalletId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                "Wallet retrieved successfully."
        );
    }
}