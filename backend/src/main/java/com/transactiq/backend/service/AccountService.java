
package com.transactiq.backend.service;

import com.transactiq.backend.dto.AccountResponse;
import com.transactiq.backend.entity.AccountType;
import com.transactiq.backend.entity.BankAccount;
import com.transactiq.backend.entity.User;
import com.transactiq.backend.repository.BankAccountRepository;
import com.transactiq.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private final BankAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(
            BankAccountRepository accountRepository,
            UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AccountResponse createAccount(String email, AccountType type) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        BankAccount account = new BankAccount();

        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(type);
        account.setBalance(new BigDecimal("0.00"));
        account.setStatus("ACTIVE");
        account.setUser(user);

        BankAccount savedAccount = accountRepository.save(account);

        return convertToResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(String email) {

        return accountRepository
                .findAllByUser_EmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id, String email) {

        BankAccount account = accountRepository
                .findByIdAndUser_Email(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found or access denied"));

        return convertToResponse(account);
    }

    private String generateAccountNumber() {

        String accountNumber;

        do {
            long number = 100000000000L
                    + random.nextLong(900000000000L);

            accountNumber = String.valueOf(number);

        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    private AccountResponse convertToResponse(BankAccount account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
