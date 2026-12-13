package com.zardigitalwallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransferRequest {

    @NotBlank(message = "Recipient email is required.")
    @Email(message = "Please provide a valid recipient email.")
    private String recipientEmail;

    @NotNull(message = "Transfer amount is required.")
    @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero.")
    @Digits(integer = 10, fraction = 2,
            message = "Transfer amount must have a maximum of 2 decimal places.")
    private BigDecimal amount;

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}