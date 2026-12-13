package com.zardigitalwallet.dto;

import java.math.BigDecimal;

public class TransferResponse {

    private Long transactionId;
    private String transactionReference;
    private String recipientEmail;
    private BigDecimal amount;
    private BigDecimal senderNewBalance;
    private String currency;
    private String status;
    private String message;

    public TransferResponse(
            Long transactionId,
            String transactionReference,
            String recipientEmail,
            BigDecimal amount,
            BigDecimal senderNewBalance,
            String currency,
            String status,
            String message) {

        this.transactionId = transactionId;
        this.transactionReference = transactionReference;
        this.recipientEmail = recipientEmail;
        this.amount = amount;
        this.senderNewBalance = senderNewBalance;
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

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getSenderNewBalance() {
        return senderNewBalance;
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
