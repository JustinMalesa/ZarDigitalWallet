package com.zardigitalwallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public class DepositRequest {

    @NotNull(message = "Deposit amount is required.")
    @DecimalMin(value = "0.01", message = "Deposit amount must be greater than zero.")
    @Digits(integer = 10, fraction = 2,
            message = "Deposit amount must have a maximum of 2 decimal places.")
    private BigDecimal amount;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}