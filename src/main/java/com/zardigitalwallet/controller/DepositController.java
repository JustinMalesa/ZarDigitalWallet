package com.zardigitalwallet.controller;

import com.zardigitalwallet.dto.DepositRequest;
import com.zardigitalwallet.dto.DepositResponse;
import com.zardigitalwallet.service.DepositService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class DepositController {

    private final DepositService depositService;

    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<DepositResponse> deposit(
            @Valid @RequestBody DepositRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        DepositResponse response =
                depositService.deposit(email, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
