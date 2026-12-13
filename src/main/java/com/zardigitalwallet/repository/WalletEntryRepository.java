package com.zardigitalwallet.repository;

import com.zardigitalwallet.entry.WalletEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletEntryRepository
        extends JpaRepository<WalletEntry, Long> {

}