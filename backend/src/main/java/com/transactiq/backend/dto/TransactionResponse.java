
package com.transactiq.backend.dto;

import com.transactiq.backend.entity.TransactionType;
import com.transactiq.backend.entity.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionResponse {

    private Long id;
    private String referenceNumber;
    private TransactionType transactionType;
    private TransactionStatus status;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime createdAt;

    public TransactionResponse(
            Long id,
            String referenceNumber,
            TransactionType transactionType,
            TransactionStatus status,
            BigDecimal amount,
            BigDecimal balanceAfter,
            LocalDateTime createdAt) {

        this.id = id;
        this.referenceNumber = referenceNumber;
        this.transactionType = transactionType;
        this.status = status;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getReferenceNumber() { return referenceNumber; }
    public TransactionType getTransactionType() { return transactionType; }
    public TransactionStatus getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
