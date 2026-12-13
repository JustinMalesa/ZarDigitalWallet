package com.zardigitalwallet.repository;

import com.zardigitalwallet.ledger.LedgerAccount;
import com.zardigitalwallet.ledger.LedgerAccountType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LedgerAccountRepository
        extends JpaRepository<LedgerAccount, Long> {

    Optional<LedgerAccount> findByWalletWalletId(Long walletId);

    Optional<LedgerAccount> findByAccountCode(String accountCode);

    Optional<LedgerAccount> findByAccountType(LedgerAccountType accountType);
}
