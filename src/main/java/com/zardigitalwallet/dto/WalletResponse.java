package com.zardigitalwallet.dto;

import java.math.BigDecimal;

public class WalletResponse {

    private Long walletId;
    private BigDecimal balance;
    private String currency;
    private String message;

    public WalletResponse(Long walletId, BigDecimal balance,
                          String currency, String message) {
        this.walletId = walletId;
        this.balance = balance;
        this.currency = currency;
        this.message = message;
    }

    public Long getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public String getMessage() {
        return message;
    }
}