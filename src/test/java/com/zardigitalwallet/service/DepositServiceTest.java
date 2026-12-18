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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepositServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private LedgerAccountRepository ledgerAccountRepository;

    @Mock
    private WalletTransactionRepository walletTransactionRepository;

    @Mock
    private WalletEntryRepository walletEntryRepository;

    @InjectMocks
    private DepositService depositService;


    @Test
    void shouldRejectZeroDeposit() {

        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("0.00"));

        assertThrows(IllegalArgumentException.class,
                () -> depositService.deposit(
                        "michael.test@example.com", request));

        verifyNoInteractions(walletRepository, ledgerAccountRepository,
                walletTransactionRepository, walletEntryRepository);
    }


    @Test
    void shouldRejectNegativeDeposit() {

        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("-50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> depositService.deposit(
                        "michael.test@example.com", request));

        verifyNoInteractions(walletRepository, ledgerAccountRepository,
                walletTransactionRepository, walletEntryRepository);
    }


    @Test
    void shouldRejectDepositWhenWalletDoesNotExist() {

        when(walletRepository.findByUserEmailForUpdate(
                "unknown@example.com"))
                .thenReturn(Optional.empty());

        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("100.00"));

        assertThrows(ResourceNotFoundException.class,
                () -> depositService.deposit(
                        "unknown@example.com", request));

        verify(walletRepository, times(1))
                .findByUserEmailForUpdate("unknown@example.com");

        verifyNoInteractions(
                ledgerAccountRepository,
                walletTransactionRepository,
                walletEntryRepository
        );
    }


    @Test
    void shouldRejectDepositWhenSystemFundingAccountDoesNotExist() {

        Wallet wallet = new Wallet();
        wallet.setWalletId(1L);
        wallet.setBalance(new BigDecimal("100.00"));

        when(walletRepository.findByUserEmailForUpdate(
                "michael.test@example.com"))
                .thenReturn(Optional.of(wallet));

        when(ledgerAccountRepository.findByAccountCode(
                "SYSTEM_FUNDING_ZAR"))
                .thenReturn(Optional.empty());

        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("50.00"));

        assertThrows(IllegalStateException.class,
                () -> depositService.deposit(
                        "michael.test@example.com", request));

        verify(walletRepository, times(1))
                .findByUserEmailForUpdate("michael.test@example.com");

        verify(ledgerAccountRepository, times(1))
                .findByAccountCode("SYSTEM_FUNDING_ZAR");

        verifyNoInteractions(walletTransactionRepository, walletEntryRepository);
    }


    @Test
    void shouldRejectDepositWhenCustomerLedgerAccountDoesNotExist() {

        Wallet wallet = new Wallet();
        wallet.setWalletId(1L);
        wallet.setBalance(new BigDecimal("100.00"));

        LedgerAccount systemAccount = new LedgerAccount();

        when(walletRepository.findByUserEmailForUpdate(
                "michael.test@example.com"))
                .thenReturn(Optional.of(wallet));

        when(ledgerAccountRepository.findByAccountCode(
                "SYSTEM_FUNDING_ZAR"))
                .thenReturn(Optional.of(systemAccount));

        when(ledgerAccountRepository.findByWalletWalletId(1L))
                .thenReturn(Optional.empty());

        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("50.00"));

        assertThrows(IllegalStateException.class,
                () -> depositService.deposit(
                        "michael.test@example.com", request));

        verifyNoInteractions(walletTransactionRepository, walletEntryRepository);
    }


    @Test
    void shouldCompleteSuccessfulDeposit() {

        // Arrange: Create a wallet with an existing balance of R100
        Wallet wallet = new Wallet();
        wallet.setWalletId(1L);
        wallet.setBalance(new BigDecimal("100.00"));

        // Create the system and customer ledger accounts
        LedgerAccount systemAccount = new LedgerAccount();
        LedgerAccount customerAccount = new LedgerAccount();

        // Mock the wallet lookup
        when(walletRepository.findByUserEmailForUpdate(
                "michael.test@example.com"))
                .thenReturn(Optional.of(wallet));

        // Mock the system funding account lookup
        when(ledgerAccountRepository.findByAccountCode(
                "SYSTEM_FUNDING_ZAR"))
                .thenReturn(Optional.of(systemAccount));

        // Mock the customer ledger account lookup
        when(ledgerAccountRepository.findByWalletWalletId(1L))
                .thenReturn(Optional.of(customerAccount));

        // Give the saved transaction an ID
        when(walletTransactionRepository.save(any(WalletTransaction.class)))
                .thenAnswer(invocation -> {
                    WalletTransaction transaction = invocation.getArgument(0);
                    transaction.setTransactionId(100L);
                    return transaction;
                });

        // Create a deposit request for R250
        DepositRequest request = new DepositRequest();
        request.setAmount(new BigDecimal("250.00"));

        // Act: Execute the deposit
        DepositResponse response = depositService.deposit(
                "michael.test@example.com", request);

        // Assert: Check the wallet balance
        assertEquals(new BigDecimal("350.00"), wallet.getBalance());
        assertEquals(new BigDecimal("350.00"), response.getNewBalance());

        // Check the response
        assertEquals(100L, response.getTransactionId());
        assertEquals("COMPLETED", response.getStatus());

        // Capture the two ledger entries
        ArgumentCaptor<WalletEntry> entryCaptor =
                ArgumentCaptor.forClass(WalletEntry.class);

        verify(walletEntryRepository, times(2))
                .save(entryCaptor.capture());

        List<WalletEntry> entries = entryCaptor.getAllValues();

        // First entry: system funding DEBIT
        assertEquals(EntryType.DEBIT, entries.get(0).getEntryType());
        assertEquals(systemAccount, entries.get(0).getAccount());

        // Second entry: customer CREDIT
        assertEquals(EntryType.CREDIT, entries.get(1).getEntryType());
        assertEquals(customerAccount, entries.get(1).getAccount());

        // Both ledger entries must contain R250
        assertEquals(new BigDecimal("250.00"), entries.get(0).getAmount());
        assertEquals(new BigDecimal("250.00"), entries.get(1).getAmount());

        // Check the transaction type and final status
        assertEquals(TransactionType.DEPOSIT,
                entries.get(0).getTransaction().getTransactionType());

        assertEquals(TransactionStatus.COMPLETED,
                entries.get(0).getTransaction().getStatus());

        // Check that the transaction was saved twice
        verify(walletTransactionRepository, times(2))
                .save(any(WalletTransaction.class));

        // Check that the wallet balance was saved
        verify(walletRepository, times(1)).save(wallet);
    }
}