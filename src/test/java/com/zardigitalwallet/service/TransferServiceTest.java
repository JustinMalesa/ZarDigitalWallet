package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.TransferRequest;
import com.zardigitalwallet.entry.EntryType;
import com.zardigitalwallet.entry.WalletEntry;
import com.zardigitalwallet.exception.ResourceNotFoundException;
import com.zardigitalwallet.ledger.LedgerAccount;
import com.zardigitalwallet.repository.LedgerAccountRepository;
import com.zardigitalwallet.repository.WalletEntryRepository;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.repository.WalletTransactionRepository;
import com.zardigitalwallet.transaction.TransactionStatus;
import com.zardigitalwallet.transaction.WalletTransaction;
import com.zardigitalwallet.user.User;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private LedgerAccountRepository ledgerAccountRepository;

    @Mock
    private WalletTransactionRepository walletTransactionRepository;

    @Mock
    private WalletEntryRepository walletEntryRepository;

    @InjectMocks
    private TransferService transferService;


    @Test
    void shouldRejectTransferToSelf() {

        TransferRequest request = new TransferRequest();
        request.setRecipientEmail("michael.test@example.com");
        request.setAmount(new BigDecimal("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(
                        "michael.test@example.com", request));

        verifyNoInteractions(
                walletRepository,
                ledgerAccountRepository,
                walletTransactionRepository,
                walletEntryRepository
        );
    }


    @Test
    void shouldRejectTransferWhenBalanceIsInsufficient() {

        User michael = new User();
        michael.setEmail("michael.test@example.com");

        User sarah = new User();
        sarah.setEmail("sarah.test@example.com");

        Wallet michaelWallet = new Wallet();
        michaelWallet.setWalletId(1L);
        michaelWallet.setUser(michael);
        michaelWallet.setBalance(new BigDecimal("100.00"));

        Wallet sarahWallet = new Wallet();
        sarahWallet.setWalletId(2L);
        sarahWallet.setUser(sarah);
        sarahWallet.setBalance(new BigDecimal("0.00"));

        when(walletRepository.findWalletsByUserEmailsForUpdate(
                List.of("michael.test@example.com", "sarah.test@example.com")))
                .thenReturn(List.of(michaelWallet, sarahWallet));

        TransferRequest request = new TransferRequest();
        request.setRecipientEmail("sarah.test@example.com");
        request.setAmount(new BigDecimal("150.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(
                        "michael.test@example.com", request));

        assertEquals(
                new BigDecimal("100.00"),
                michaelWallet.getBalance()
        );

        verifyNoInteractions(
                ledgerAccountRepository,
                walletTransactionRepository,
                walletEntryRepository
        );
    }


    @Test
    void shouldCompleteSuccessfulTransfer() {

        User michael = new User();
        michael.setEmail("michael.test@example.com");

        User sarah = new User();
        sarah.setEmail("sarah.test@example.com");

        Wallet michaelWallet = new Wallet();
        michaelWallet.setWalletId(1L);
        michaelWallet.setUser(michael);
        michaelWallet.setBalance(new BigDecimal("500.00"));

        Wallet sarahWallet = new Wallet();
        sarahWallet.setWalletId(2L);
        sarahWallet.setUser(sarah);
        sarahWallet.setBalance(new BigDecimal("50.00"));

        LedgerAccount michaelAccount = new LedgerAccount();
        michaelAccount.setWallet(michaelWallet);

        LedgerAccount sarahAccount = new LedgerAccount();
        sarahAccount.setWallet(sarahWallet);

        when(walletRepository.findWalletsByUserEmailsForUpdate(
                List.of("michael.test@example.com", "sarah.test@example.com")))
                .thenReturn(List.of(michaelWallet, sarahWallet));

        when(ledgerAccountRepository.findByWalletWalletId(1L))
                .thenReturn(Optional.of(michaelAccount));

        when(ledgerAccountRepository.findByWalletWalletId(2L))
                .thenReturn(Optional.of(sarahAccount));

        when(walletTransactionRepository.save(any(WalletTransaction.class)))
                .thenAnswer(invocation -> {
                    WalletTransaction transaction = invocation.getArgument(0);
                    transaction.setTransactionId(100L);
                    return transaction;
                });

        TransferRequest request = new TransferRequest();
        request.setRecipientEmail("sarah.test@example.com");
        request.setAmount(new BigDecimal("150.00"));

        transferService.transfer("michael.test@example.com", request);

        assertEquals(
                new BigDecimal("350.00"),
                michaelWallet.getBalance()
        );

        assertEquals(
                new BigDecimal("200.00"),
                sarahWallet.getBalance()
        );

        ArgumentCaptor<WalletTransaction> transactionCaptor =
                ArgumentCaptor.forClass(WalletTransaction.class);

        verify(walletTransactionRepository, times(2))
                .save(transactionCaptor.capture());

        WalletTransaction savedTransaction =
                transactionCaptor.getValue();

        assertEquals(100L, savedTransaction.getTransactionId());
        assertEquals(TransactionStatus.COMPLETED, savedTransaction.getStatus());

        ArgumentCaptor<WalletEntry> entryCaptor =
                ArgumentCaptor.forClass(WalletEntry.class);

        verify(walletEntryRepository, times(2))
                .save(entryCaptor.capture());

        List<WalletEntry> savedEntries = entryCaptor.getAllValues();

        assertEquals(2, savedEntries.size());

        assertEquals(EntryType.DEBIT, savedEntries.get(0).getEntryType());
        assertEquals(michaelAccount, savedEntries.get(0).getAccount());
        assertEquals(new BigDecimal("150.00"), savedEntries.get(0).getAmount());

        assertEquals(EntryType.CREDIT, savedEntries.get(1).getEntryType());
        assertEquals(sarahAccount, savedEntries.get(1).getAccount());
        assertEquals(new BigDecimal("150.00"), savedEntries.get(1).getAmount());

        verify(walletRepository, times(2)).save(any(Wallet.class));
    }


    @Test
    void shouldRejectTransferWhenRecipientWalletDoesNotExist() {

        User michael = new User();
        michael.setEmail("michael.test@example.com");

        Wallet michaelWallet = new Wallet();
        michaelWallet.setWalletId(1L);
        michaelWallet.setUser(michael);
        michaelWallet.setBalance(new BigDecimal("500.00"));

        when(walletRepository.findWalletsByUserEmailsForUpdate(
                List.of("michael.test@example.com", "unknown@example.com")))
                .thenReturn(List.of(michaelWallet));

        TransferRequest request = new TransferRequest();
        request.setRecipientEmail("unknown@example.com");
        request.setAmount(new BigDecimal("100.00"));

        assertThrows(ResourceNotFoundException.class,
                () -> transferService.transfer(
                        "michael.test@example.com", request));

        assertEquals(
                new BigDecimal("500.00"),
                michaelWallet.getBalance()
        );

        verifyNoInteractions(
                ledgerAccountRepository,
                walletTransactionRepository,
                walletEntryRepository
        );
    }
}