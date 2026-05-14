package com.bank.controller;

import com.bank.entity.Account;
import com.bank.entity.Card;
import com.bank.entity.Transaction;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.CardRepository;
import com.bank.repository.UserRepository;
import com.bank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;

    @GetMapping("/user")
    public ResponseEntity<List<TransactionResponse>> getMyTransactions(Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        List<TransactionResponse> txs = transactionService.getTransactionsByUser(user).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(txs);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(@PathVariable String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        List<TransactionResponse> txs = transactionService.getTransactionsByAccount(account).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(txs);
    }

    @GetMapping("/card/{cardNumber}")
    public ResponseEntity<List<TransactionResponse>> getCardTransactions(@PathVariable String cardNumber) {
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        List<TransactionResponse> txs = transactionService.getTransactionsByCard(card).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(txs);
    }

    public record TransactionResponse(
            UUID txid,
            BigDecimal amount,
            BigDecimal txFee,
            String sender,
            String receiver,
            Instant createdAt,
            Instant updatedAt,
            com.bank.entity.Status status,
            com.bank.entity.Type type,
            UUID accountId,
            UUID cardid
    ) {
        static TransactionResponse from(Transaction tx) {
            return new TransactionResponse(
                    tx.getTxid(),
                    tx.getAmount(),
                    tx.getTxFee(),
                    tx.getSender(),
                    tx.getReceiver(),
                    tx.getCreatedAt(),
                    tx.getUpdatedAt(),
                    tx.getStatus(),
                    tx.getType(),
                    tx.getAccount() == null ? null : tx.getAccount().getAccountId(),
                    tx.getCard() == null ? null : tx.getCard().getCardid()
            );
        }
    }
}
