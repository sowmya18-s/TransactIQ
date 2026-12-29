package com.transactiq.backend.repository;

import com.transactiq.backend.entity.BankTransaction;
import com.transactiq.backend.entity.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BankTransactionRepository
        extends JpaRepository<BankTransaction, Long> {

    List<BankTransaction> findAllByAccount_IdAndAccount_User_EmailOrderByCreatedAtDesc(
            Long accountId,
            String email
    );

    @Query("""
        SELECT t FROM BankTransaction t
        WHERE t.account.id = :accountId
        AND t.account.user.email = :email
        AND (:type IS NULL OR t.transactionType = :type)
        AND (:startDate IS NULL OR t.createdAt >= :startDate)
        AND (:endDate IS NULL OR t.createdAt < :endDate)
        """)
    Page<BankTransaction> findFilteredTransactions(
            @Param("accountId") Long accountId,
            @Param("email") String email,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}