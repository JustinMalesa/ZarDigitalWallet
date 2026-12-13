package com.zardigitalwallet.dto;

import com.zardigitalwallet.transaction.TransactionStatus;
import com.zardigitalwallet.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionHistoryResponse {

    private Long transactionId;
    private String transactionReference;
    private TransactionType transactionType;
    private BigDecimal amount;
    private TransactionStatus status;
    private String description;
    private Long sourceWalletId;
    private Long destinationWalletId;
    private LocalDateTime createdAt;

    public TransactionHistoryResponse(
            Long transactionId,
            String transactionReference,
            TransactionType transactionType,
            BigDecimal amount,
            TransactionStatus status,
            String description,
            Long sourceWalletId,
            Long destinationWalletId,
            LocalDateTime createdAt) {

        this.transactionId = transactionId;
        this.transactionReference = transactionReference;
        this.transactionType = transactionType;
        this.amount = amount;
        this.status = status;
        this.description = description;
        this.sourceWalletId = sourceWalletId;
        this.destinationWalletId = destinationWalletId;
        this.createdAt = createdAt;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public Long getSourceWalletId() {
        return sourceWalletId;
    }

    public Long getDestinationWalletId() {
        return destinationWalletId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}