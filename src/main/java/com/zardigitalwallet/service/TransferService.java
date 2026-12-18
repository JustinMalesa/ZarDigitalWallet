package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.TransferRequest;
import com.zardigitalwallet.dto.TransferResponse;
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
import java.util.List;
import java.util.UUID;

@Service
public class TransferService {

    private final WalletRepository walletRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WalletEntryRepository walletEntryRepository;

    public TransferService(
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
    public TransferResponse transfer(
            String senderEmail,
            TransferRequest request) {

        // 1. Validate the transfer amount
        BigDecimal amount = request.getAmount();

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero."
            );
        }

        // 2. Validate and retrieve the recipient email
        if (request.getRecipientEmail() == null ||
                request.getRecipientEmail().isBlank()) {

            throw new IllegalArgumentException(
                    "Recipient email is required."
            );
        }

        String recipientEmail = request.getRecipientEmail().trim();

        // 3. Prevent self-transfers using email
        if (senderEmail.equalsIgnoreCase(recipientEmail)) {

            throw new IllegalArgumentException(
                    "You cannot transfer money to yourself."
            );
        }

        // 4. Find and lock both wallets
        List<Wallet> wallets = walletRepository
                .findWalletsByUserEmailsForUpdate(
                        List.of(senderEmail, recipientEmail)
                );

        // 5. Identify the sender wallet
        Wallet senderWallet = wallets.stream()
                .filter(wallet -> wallet.getUser().getEmail()
                        .equalsIgnoreCase(senderEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sender wallet not found."
                ));

        // 6. Identify the recipient wallet
        Wallet recipientWallet = wallets.stream()
                .filter(wallet -> wallet.getUser().getEmail()
                        .equalsIgnoreCase(recipientEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recipient wallet not found."
                ));

        // 7. Prevent self-transfers using wallet IDs
        if (senderWallet.getWalletId().equals(
                recipientWallet.getWalletId())) {

            throw new IllegalArgumentException(
                    "You cannot transfer money to yourself."
            );
        }

        // 8. Check the sender's available balance
        if (senderWallet.getBalance().compareTo(amount) < 0) {

            throw new IllegalArgumentException(
                    "Insufficient wallet balance."
            );
        }

        // 9. Find the sender's ledger account
        LedgerAccount senderAccount = ledgerAccountRepository
                .findByWalletWalletId(senderWallet.getWalletId())
                .orElseThrow(() -> new IllegalStateException(
                        "Sender ledger account was not found."
                ));

        // 10. Find the recipient's ledger account
        LedgerAccount recipientAccount = ledgerAccountRepository
                .findByWalletWalletId(recipientWallet.getWalletId())
                .orElseThrow(() -> new IllegalStateException(
                        "Recipient ledger account was not found."
                ));

        // 11. Generate a unique transaction reference
        String transactionReference = "TRF-" + UUID.randomUUID();

        // 12. Create the transfer transaction
        WalletTransaction transaction = new WalletTransaction();

        transaction.setTransactionReference(transactionReference);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription("Wallet transfer");
        transaction.setSourceWallet(senderWallet);
        transaction.setDestinationWallet(recipientWallet);
        transaction.setCreatedAt(LocalDateTime.now());

        WalletTransaction savedTransaction =
                walletTransactionRepository.save(transaction);

        // 13. Create the sender's debit ledger entry
        WalletEntry debitEntry = new WalletEntry();

        debitEntry.setTransaction(savedTransaction);
        debitEntry.setAccount(senderAccount);
        debitEntry.setEntryType(EntryType.DEBIT);
        debitEntry.setAmount(amount);
        debitEntry.setCreatedAt(LocalDateTime.now());

        walletEntryRepository.save(debitEntry);

        // 14. Create the recipient's credit ledger entry
        WalletEntry creditEntry = new WalletEntry();

        creditEntry.setTransaction(savedTransaction);
        creditEntry.setAccount(recipientAccount);
        creditEntry.setEntryType(EntryType.CREDIT);
        creditEntry.setAmount(amount);
        creditEntry.setCreatedAt(LocalDateTime.now());

        walletEntryRepository.save(creditEntry);

        // 15. Calculate the new wallet balances
        BigDecimal senderNewBalance =
                senderWallet.getBalance().subtract(amount);

        BigDecimal recipientNewBalance =
                recipientWallet.getBalance().add(amount);

        // 16. Update the sender's wallet
        senderWallet.setBalance(senderNewBalance);
        walletRepository.save(senderWallet);

        // 17. Update the recipient's wallet
        recipientWallet.setBalance(recipientNewBalance);
        walletRepository.save(recipientWallet);

        // 18. Mark the transaction as completed
        savedTransaction.setStatus(TransactionStatus.COMPLETED);
        walletTransactionRepository.save(savedTransaction);

        // 19. Return the transfer response
        return new TransferResponse(
                savedTransaction.getTransactionId(),
                savedTransaction.getTransactionReference(),
                recipientEmail,
                amount,
                senderNewBalance,
                senderWallet.getCurrency(),
                savedTransaction.getStatus().name(),
                "Transfer completed successfully."
        );
    }
}