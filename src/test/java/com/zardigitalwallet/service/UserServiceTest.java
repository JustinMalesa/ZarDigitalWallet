package com.zardigitalwallet.service;

import com.zardigitalwallet.dto.RegisterRequest;
import com.zardigitalwallet.dto.RegisterResponse;
import com.zardigitalwallet.ledger.LedgerAccount;
import com.zardigitalwallet.ledger.LedgerAccountType;
import com.zardigitalwallet.repository.LedgerAccountRepository;
import com.zardigitalwallet.repository.UserRepository;
import com.zardigitalwallet.repository.WalletRepository;
import com.zardigitalwallet.user.User;
import com.zardigitalwallet.wallet.Wallet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private LedgerAccountRepository ledgerAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;


    @Test
    void shouldRegisterUserSuccessfully() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Michael Test");
        request.setEmail("michael.test@example.com");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("michael.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setUserId(1L);
                    return user;
                });

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> {
                    Wallet wallet = invocation.getArgument(0);
                    wallet.setWalletId(10L);
                    return wallet;
                });

        // Act
        RegisterResponse response = userService.registerUser(request);

        // Assert
        assertEquals(1L, response.getUserId());
        assertEquals("Michael Test", response.getFullName());
        assertEquals("michael.test@example.com", response.getEmail());
        assertEquals("Account registered successfully.", response.getMessage());

        verify(userRepository).save(any(User.class));
        verify(walletRepository).save(any(Wallet.class));
        verify(ledgerAccountRepository).save(any(LedgerAccount.class));
    }


    @Test
    void shouldRejectDuplicateEmail() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Michael Test");
        request.setEmail("michael.test@example.com");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("michael.test@example.com"))
                .thenReturn(true);

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(request)
        );

        assertEquals(
                "An account with this email already exists.",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(
                walletRepository,
                ledgerAccountRepository,
                passwordEncoder
        );
    }


    @Test
    void shouldHashPasswordBeforeSavingUser() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Sarah Test");
        request.setEmail("sarah.test@example.com");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("sarah.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setUserId(2L);
                    return user;
                });

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> {
                    Wallet wallet = invocation.getArgument(0);
                    wallet.setWalletId(20L);
                    return wallet;
                });

        // Act
        userService.registerUser(request);

        // Assert
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("hashedPassword", savedUser.getPasswordHash());

        verify(passwordEncoder).encode("Password123");
    }


    @Test
    void shouldCreateWalletWithZeroZarBalance() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Michael Test");
        request.setEmail("michael.test@example.com");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("michael.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setUserId(1L);
                    return user;
                });

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> {
                    Wallet wallet = invocation.getArgument(0);
                    wallet.setWalletId(10L);
                    return wallet;
                });

        // Act
        userService.registerUser(request);

        // Assert
        ArgumentCaptor<Wallet> walletCaptor =
                ArgumentCaptor.forClass(Wallet.class);

        verify(walletRepository).save(walletCaptor.capture());

        Wallet savedWallet = walletCaptor.getValue();

        assertEquals(BigDecimal.ZERO, savedWallet.getBalance());
        assertEquals("ZAR", savedWallet.getCurrency());
        assertEquals(1L, savedWallet.getUser().getUserId());
    }


    @Test
    void shouldCreateCustomerLedgerAccount() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Sarah Test");
        request.setEmail("sarah.test@example.com");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("sarah.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setUserId(2L);
                    return user;
                });

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> {
                    Wallet wallet = invocation.getArgument(0);
                    wallet.setWalletId(20L);
                    return wallet;
                });

        // Act
        userService.registerUser(request);

        // Assert
        ArgumentCaptor<LedgerAccount> accountCaptor =
                ArgumentCaptor.forClass(LedgerAccount.class);

        verify(ledgerAccountRepository).save(accountCaptor.capture());

        LedgerAccount savedAccount = accountCaptor.getValue();

        assertEquals("WALLET_20", savedAccount.getAccountCode());
        assertEquals(
                "Customer Wallet Account - 20",
                savedAccount.getAccountName()
        );
        assertEquals(
                LedgerAccountType.CUSTOMER_WALLET,
                savedAccount.getAccountType()
        );
        assertEquals(20L, savedAccount.getWallet().getWalletId());
    }

    @Test
    void shouldNormaliseEmailBeforeRegisteringUser() {

        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Justin Test");
        request.setEmail("  Justin.Test@Example.com  ");
        request.setPassword("Password123");

        when(userRepository.existsByEmail("justin.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setUserId(3L);
                    return user;
                });

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> {
                    Wallet wallet = invocation.getArgument(0);
                    wallet.setWalletId(30L);
                    return wallet;
                });

        // Act
        RegisterResponse response = userService.registerUser(request);

        // Assert
        assertEquals("justin.test@example.com", response.getEmail());

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertEquals(
                "justin.test@example.com",
                userCaptor.getValue().getEmail()
        );

        verify(userRepository).existsByEmail("justin.test@example.com");
    }
}