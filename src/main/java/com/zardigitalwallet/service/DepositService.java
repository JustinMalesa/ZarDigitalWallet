package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.DepositRequest;
import com.zardigitalwallet.dto.DepositResponse;
import com.zardigitalwallet.entry.EntryType;
import com.zardigitalwallet.entry.WalletEntry;
import com.zardigitalwallet.exception.ResourceNotFoundException;
import com.zardigitalwallet.ledger.LedgerAccount;
import com.zardigitalwallet.repository.LedgerAccountRepository;
import com.zardigitalwallet.repository.WalletEntryRepository;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.repository.WalletTransactionRepository;
import com.zardigitalwallet.transaction.TransactionStatus;
import com.zardigitalwallet.transaction.TransactionType;
import com.zardigitalwallet.transaction.WalletTransaction;
import com.zardigitalwallet.wallet.Wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DepositService {

    private static final String SYSTEM_FUNDING_ACCOUNT_CODE =
            "SYSTEM_FUNDING_ZAR";

    private final WalletRepository walletRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WalletEntryRepository walletEntryRepository;

    public DepositService(
            WalletRepository walletRepository,
            LedgerAccountRepository ledgerAccountRepository,
            WalletTransactionRepository walletTransactionRepository,
            WalletEntryRepository walletEntryRepository) {

        this.walletRepository = walletRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.walletEntryRepository = walletEntryRepository;
    }

    @Transactional
    public DepositResponse deposit(String email, DepositRequest request) {

        // 1. Validate the deposit amount
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Deposit amount must be greater than zero."
            );
        }

        // 2. Find and lock the customer's wallet
        Wallet wallet = walletRepository
                .findByUserEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found.")
                );

        // 3. Find the system funding account
        LedgerAccount systemAccount = ledgerAccountRepository
                .findByAccountCode(SYSTEM_FUNDING_ACCOUNT_CODE)
                .orElseThrow(() -> new IllegalStateException(
                        "System funding account was not found."
                ));

        // 4. Find the customer's ledger account
        LedgerAccount customerAccount = ledgerAccountRepository
                .findByWalletWalletId(wallet.getWalletId())
                .orElseThrow(() -> new IllegalStateException(
                        "Customer ledger account was not found."
                ));

        // 5. Generate a unique transaction reference
        String transactionReference =
                "DEP-" + UUID.randomUUID();

        // 6. Create the deposit transaction
        WalletTransaction transaction = new WalletTransaction();

        transaction.setTransactionReference(transactionReference);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription("Wallet deposit");
        transaction.setSourceWallet(null);
        transaction.setDestinationWallet(wallet);
        transaction.setCreatedAt(LocalDateTime.now());

        WalletTransaction savedTransaction =
                walletTransactionRepository.save(transaction);

        // 7. Create the debit entry for the system funding account
        WalletEntry debitEntry = new WalletEntry();

        debitEntry.setTransaction(savedTransaction);
        debitEntry.setAccount(systemAccount);
        debitEntry.setEntryType(EntryType.DEBIT);
        debitEntry.setAmount(amount);
        debitEntry.setCreatedAt(LocalDateTime.now());

        walletEntryRepository.save(debitEntry);

        // 8. Create the credit entry for the customer's account
        WalletEntry creditEntry = new WalletEntry();

        creditEntry.setTransaction(savedTransaction);
        creditEntry.setAccount(customerAccount);
        creditEntry.setEntryType(EntryType.CREDIT);
        creditEntry.setAmount(amount);
        creditEntry.setCreatedAt(LocalDateTime.now());

        walletEntryRepository.save(creditEntry);

        // 9. Update the customer's wallet balance
        BigDecimal newBalance = wallet.getBalance().add(amount);

        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        // 10. Mark the transaction as completed
        savedTransaction.setStatus(TransactionStatus.COMPLETED);

        walletTransactionRepository.save(savedTransaction);

        // 11. Return the deposit result
        return new DepositResponse(
                savedTransaction.getTransactionId(),
                savedTransaction.getTransactionReference(),
                amount,
                newBalance,
                wallet.getCurrency(),
                savedTransaction.getStatus().name(),
                "Deposit completed successfully."
        );
    }
}