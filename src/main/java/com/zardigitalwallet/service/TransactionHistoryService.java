package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.TransactionHistoryResponse;
import com.zardigitalwallet.exception.ResourceNotFoundException;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.repository.WalletTransactionRepository;
import com.zardigitalwallet.transaction.WalletTransaction;
import com.zardigitalwallet.wallet.Wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionHistoryService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    public TransactionHistoryService(
            WalletRepository walletRepository,
            WalletTransactionRepository transactionRepository) {

        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionHistoryResponse> getTransactionHistory(String email) {

        Wallet wallet = walletRepository.findByUserEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found."));

        List<WalletTransaction> transactions =
                transactionRepository
                        .findBySourceWalletWalletIdOrDestinationWalletWalletIdOrderByCreatedAtDesc(
                                wallet.getWalletId(),
                                wallet.getWalletId()
                        );

        return transactions.stream()
                .map(transaction -> new TransactionHistoryResponse(
                        transaction.getTransactionId(),
                        transaction.getTransactionReference(),
                        transaction.getTransactionType(),
                        transaction.getAmount(),
                        transaction.getStatus(),
                        transaction.getDescription(),
                        transaction.getSourceWallet() != null
                                ? transaction.getSourceWallet().getWalletId()
                                : null,
                        transaction.getDestinationWallet() != null
                                ? transaction.getDestinationWallet().getWalletId()
                                : null,
                        transaction.getCreatedAt()
                ))
                .toList();
    }
}