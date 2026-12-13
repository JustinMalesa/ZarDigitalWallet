package com.zardigitalwallet.repository;

import com.zardigitalwallet.transaction.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, Long> {

    Optional<WalletTransaction> findByTransactionReference(
            String transactionReference
    );
}