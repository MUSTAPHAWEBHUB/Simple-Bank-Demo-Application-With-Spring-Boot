package com.bank.service;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.dto.AccountDto;
import com.bank.entity.Account;
import com.bank.entity.Status;
import com.bank.entity.Type;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import com.bank.service.helper.AccountHelper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final AccountHelper accountHelper;
    private final CurrencyService currencyService;
    private final TransactionService transactionService;

    @Transactional
    public Account createAccount(AccountDto accountDto, User user) {
        return accountHelper.createAccount(accountDto, user);
    }

    public List<Account> getUserAccounts(UUID uid) {
        return accountRepository.findAllByOwnerUid(uid);
    }

    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        Account savedAccount = accountRepository.save(account);

        transactionService.createTransaction(
                amount,
                BigDecimal.ZERO,
                account.getOwner(),
                "EXTERNAL_SOURCE",
                account.getAccountNumber(),
                Status.COMPLETED,
                Type.DEPOSIT,
                account,
                null
        );

        return savedAccount;
    }

    @Transactional
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // Handle currency conversion if currencies are different
        BigDecimal amountInTargetCurrency = currencyService.convert(amount, fromAccount.getCurrency(), toAccount.getCurrency());

        // Update balances
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amountInTargetCurrency));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // Record transactions
        transactionService.createTransaction(
                amount,
                BigDecimal.ZERO,
                fromAccount.getOwner(),
                fromAccountNumber,
                toAccountNumber,
                Status.COMPLETED,
                Type.TRANSFER,
                fromAccount,
                null
        );

        // If target is different owner, maybe also record for them? 
        // In this case, we usually record one transaction entry but we can record two if needed.
        // For simplicity, we record the main transfer.
    }
}
