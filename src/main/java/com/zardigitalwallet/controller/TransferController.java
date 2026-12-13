package com.zardigitalwallet.controller;

import com.zardigitalwallet.dto.TransferRequest;
import com.zardigitalwallet.dto.TransferResponse;
import com.zardigitalwallet.service.TransferService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication) {

        String senderEmail = authentication.getName();

        TransferResponse response =
                transferService.transfer(senderEmail, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}