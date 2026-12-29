
package com.transactiq.backend.repository;

import com.transactiq.backend.entity.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByAccountNumber(String accountNumber);

    List<BankAccount> findAllByUser_EmailOrderByCreatedAtDesc(String email);

    Optional<BankAccount> findByIdAndUser_Email(Long id, String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM BankAccount a WHERE a.id = :id AND a.user.email = :email")
    Optional<BankAccount> findByIdAndUserEmailForUpdate(
            @Param("id") Long id,
            @Param("email") String email
    );
}
