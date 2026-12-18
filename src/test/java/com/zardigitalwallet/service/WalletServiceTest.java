package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.WalletResponse;
import com.zardigitalwallet.exception.ResourceNotFoundException;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.wallet.Wallet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletService walletService;

    @Test
    void shouldRetrieveWalletBalanceSuccessfully() {

        // Arrange
        Wallet wallet = new Wallet();
        wallet.setWalletId(1L);
        wallet.setBalance(new BigDecimal("500.00"));

        when(walletRepository.findByUserEmail("michael.test@example.com"))
                .thenReturn(Optional.of(wallet));

        // Act
        WalletResponse response = walletService.getWalletBalance(
                "michael.test@example.com");

        // Assert
        assertEquals(1L, response.getWalletId());
        assertEquals(new BigDecimal("500.00"), response.getBalance());
        assertEquals("Wallet retrieved successfully.", response.getMessage());

        verify(walletRepository, times(1))
                .findByUserEmail("michael.test@example.com");
    }

    @Test
    void shouldFindWalletUsingCorrectEmail() {

        // Arrange
        String email = "sarah.test@example.com";

        Wallet wallet = new Wallet();
        wallet.setWalletId(2L);
        wallet.setBalance(new BigDecimal("150.00"));

        when(walletRepository.findByUserEmail(email))
                .thenReturn(Optional.of(wallet));

        // Act
        WalletResponse response = walletService.getWalletBalance(email);

        // Assert
        assertEquals(2L, response.getWalletId());
        assertEquals(new BigDecimal("150.00"), response.getBalance());

        verify(walletRepository).findByUserEmail(email);
    }

    @Test
    void shouldThrowExceptionWhenWalletDoesNotExist() {

        // Arrange
        String email = "unknown@example.com";

        when(walletRepository.findByUserEmail(email))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> walletService.getWalletBalance(email)
        );

        assertEquals("Wallet not found.", exception.getMessage());

        verify(walletRepository, times(1))
                .findByUserEmail(email);
    }
}