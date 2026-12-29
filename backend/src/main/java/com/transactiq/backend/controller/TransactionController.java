package com.transactiq.backend.controller;

import com.transactiq.backend.dto.MoneyRequest;
import com.transactiq.backend.dto.TransactionResponse;
import com.transactiq.backend.entity.TransactionType;
import com.transactiq.backend.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit/{accountId}")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyRequest request,
            Authentication authentication) {

        TransactionResponse response = transactionService.deposit(
                accountId,
                authentication.getName(),
                request.getAmount()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/withdraw/{accountId}")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyRequest request,
            Authentication authentication) {

        TransactionResponse response = transactionService.withdraw(
                accountId,
                authentication.getName(),
                request.getAmount()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(
            @PathVariable Long accountId,
            Authentication authentication) {

        return ResponseEntity.ok(
                transactionService.getTransactionHistory(
                        accountId,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/account/{accountId}/page")
    public ResponseEntity<Page<TransactionResponse>> getFilteredHistory(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            Authentication authentication) {

        return ResponseEntity.ok(
                transactionService.getFilteredTransactionHistory(
                        accountId,
                        authentication.getName(),
                        page,
                        size,
                        type,
                        startDate,
                        endDate
                )
        );
    }
}