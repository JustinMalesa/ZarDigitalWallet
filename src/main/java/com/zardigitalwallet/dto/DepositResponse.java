package com.zardigitalwallet.dto;

import java.math.BigDecimal;

public class DepositResponse {

    private Long transactionId;
    private String transactionReference;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private String currency;
    private String status;
    private String message;

    public DepositResponse(
            Long transactionId,
            String transactionReference,
            BigDecimal amount,
            BigDecimal newBalance,
            String currency,
            String status,
            String message) {

        this.transactionId = transactionId;
        this.transactionReference = transactionReference;
        this.amount = amount;
        this.newBalance = newBalance;
        this.currency = currency;
        this.status = status;
        this.message = message;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}