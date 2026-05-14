package com.bank.controller;


import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.dto.AccountDto;
import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.repository.UserRepository;
import com.bank.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody AccountDto accountDto, Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        Account created = accountService.createAccount(accountDto, user);
        return ResponseEntity.status(201).body(AccountResponse.from(created));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getUserAccounts(Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        List<AccountResponse> accounts = accountService.getUserAccounts(user.getUid()).stream()
                .map(AccountResponse::from)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@RequestBody Map<String, Object> request) {
        String from = (String) request.get("fromAccountNumber");
        String to = (String) request.get("toAccountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        
        accountService.transfer(from, to, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/deposit")
    public ResponseEntity<AccountResponse> deposit(@RequestBody Map<String, Object> request) {
        String accountNumber = (String) request.get("accountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        
        return ResponseEntity.ok(AccountResponse.from(accountService.deposit(accountNumber, amount)));
    }

    public record AccountResponse(
            UUID accountId,
            BigDecimal balance,
            String accountName,
            String accountNumber,
            String currency,
            String code,
            String label,
            char symbol,
            Instant createdAt,
            Instant updatedAt,
            Account.Status status,
            Account.Type type
    ) {
        static AccountResponse from(Account account) {
            return new AccountResponse(
                    account.getAccountId(),
                    account.getBalance(),
                    account.getAccountName(),
                    account.getAccountNumber(),
                    account.getCurrency(),
                    account.getCode(),
                    account.getLabel(),
                    account.getSymbol(),
                    account.getCreatedAt(),
                    account.getUpdatedAt(),
                    account.getStatus(),
                    account.getType()
            );
        }
    }
}
