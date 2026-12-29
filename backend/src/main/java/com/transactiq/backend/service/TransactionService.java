package com.transactiq.backend.service;

import com.transactiq.backend.dto.TransactionResponse;
import com.transactiq.backend.entity.*;
import com.transactiq.backend.repository.BankAccountRepository;
import com.transactiq.backend.repository.BankTransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    public TransactionService(
            BankAccountRepository accountRepository,
            BankTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse deposit(
            Long accountId, String email, BigDecimal amount) {

        validateAmount(amount);

        BankAccount account = accountRepository
                .findByIdAndUserEmailForUpdate(accountId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found or access denied"));

        validateAccount(account);

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);

        BankTransaction transaction = createTransaction(
                account, TransactionType.DEPOSIT, amount, newBalance);

        return convertToResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse withdraw(
            Long accountId, String email, BigDecimal amount) {

        validateAmount(amount);

        BankAccount account = accountRepository
                .findByIdAndUserEmailForUpdate(accountId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found or access denied"));

        validateAccount(account);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient account balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);

        BankTransaction transaction = createTransaction(
                account, TransactionType.WITHDRAWAL, amount, newBalance);

        return convertToResponse(transactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(
            Long accountId, String email) {

        accountRepository.findByIdAndUser_Email(accountId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found or access denied"));

        return transactionRepository
                .findAllByAccount_IdAndAccount_User_EmailOrderByCreatedAtDesc(
                        accountId, email)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getFilteredTransactionHistory(
            Long accountId,
            String email,
            int page,
            int size,
            TransactionType type,
            LocalDate startDate,
            LocalDate endDate) {

        accountRepository.findByIdAndUser_Email(accountId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found or access denied"));

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        LocalDateTime startDateTime = startDate == null
                ? null : startDate.atStartOfDay();

        LocalDateTime endDateTime = endDate == null
                ? null : endDate.plusDays(1).atStartOfDay();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        return transactionRepository.findFilteredTransactions(
                        accountId,
                        email,
                        type,
                        startDateTime,
                        endDateTime,
                        pageable
                )
                .map(this::convertToResponse);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places");
        }
    }

    private void validateAccount(BankAccount account) {
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException(
                    "Account is not active");
        }
    }

    private BankTransaction createTransaction(
            BankAccount account,
            TransactionType type,
            BigDecimal amount,
            BigDecimal balanceAfter) {

        BankTransaction transaction = new BankTransaction();

        transaction.setReferenceNumber(UUID.randomUUID().toString());
        transaction.setTransactionType(type);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setAccount(account);

        return transaction;
    }

    private TransactionResponse convertToResponse(
            BankTransaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getReferenceNumber(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getCreatedAt()
        );
    }
}