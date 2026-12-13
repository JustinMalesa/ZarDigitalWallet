package com.zardigitalwallet.controller;

import com.zardigitalwallet.dto.TransactionHistoryResponse;
import com.zardigitalwallet.service.TransactionHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class TransactionHistoryController {

    private final TransactionHistoryService transactionHistoryService;

    public TransactionHistoryController(
            TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionHistoryResponse>> getTransactionHistory(
            Authentication authentication) {

        String email = authentication.getName();

        List<TransactionHistoryResponse> transactions =
                transactionHistoryService.getTransactionHistory(email);

        return ResponseEntity.ok(transactions);
    }
}