package com.bank.controller;

import com.bank.entity.Account;
import com.bank.entity.Card;
import com.bank.entity.Transaction;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.CardRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    @GetMapping("/overview")
    public ResponseEntity<OverviewResponse> overview() {
        return ResponseEntity.ok(new OverviewResponse(
                userRepository.count(),
                accountRepository.count(),
                cardRepository.count(),
                transactionRepository.count()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummary>> getAllUsers() {
        List<UserSummary> users = userRepository.findAll().stream()
                .map(UserSummary::from)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{uid}")
    public ResponseEntity<UserSummary> getUser(@PathVariable UUID uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(UserSummary.from(user));
    }

    @GetMapping("/users/{uid}/accounts")
    public ResponseEntity<List<AccountResponse>> getUserAccounts(@PathVariable UUID uid) {
        List<AccountResponse> accounts = accountRepository.findAllByOwnerUid(uid).stream()
                .map(AccountResponse::from)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/users/{uid}/cards")
    public ResponseEntity<List<CardResponse>> getUserCards(@PathVariable UUID uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<CardResponse> cards = cardRepository.findAllByOwner(user).stream()
                .map(CardResponse::from)
                .toList();
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/users/{uid}/transactions")
    public ResponseEntity<List<TransactionResponse>> getUserTransactions(@PathVariable UUID uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<TransactionResponse> txs = transactionRepository.findAllByOwner(user).stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(txs);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        List<TransactionResponse> txs = transactionRepository.findAll().stream()
                .map(TransactionResponse::from)
                .toList();
        return ResponseEntity.ok(txs);
    }

    @PatchMapping("/users/{uid}/roles")
    public ResponseEntity<UserSummary> updateUserRoles(
            @PathVariable UUID uid,
            @RequestBody UpdateRolesRequest request
    ) {
        if (request == null || request.roles() == null || request.roles().isEmpty()) {
            throw new IllegalArgumentException("roles are required");
        }

        List<String> normalizedRoles = request.roles().stream()
                .filter(r -> r != null && !r.isBlank())
                .map(String::trim)
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .distinct()
                .toList();

        if (normalizedRoles.isEmpty()) {
            throw new IllegalArgumentException("roles are required");
        }

        User user = userRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setRoles(normalizedRoles);
        User saved = userRepository.save(user);
        return ResponseEntity.ok(UserSummary.from(saved));
    }

    public record UpdateRolesRequest(List<String> roles) {
    }

    public record OverviewResponse(
            long users,
            long accounts,
            long cards,
            long transactions
    ) {
    }

    public record UserSummary(
            UUID uid,
            String firstname,
            String lastname,
            String username,
            LocalDate dob,
            String tel,
            String tag,
            User.Gender gender,
            List<String> roles
    ) {
        static UserSummary from(User user) {
            return new UserSummary(
                    user.getUid(),
                    user.getFirstname(),
                    user.getLastname(),
                    user.getUsername(),
                    user.getDob(),
                    user.getTel(),
                    user.getTag(),
                    user.getGender(),
                    user.getRoles()
            );
        }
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

    public record CardResponse(
            UUID cardid,
            String cardNumber,
            String last4,
            String cardHolder,
            BigDecimal balance,
            LocalDate iss,
            LocalDate exp
    ) {
        static CardResponse from(Card card) {
            String number = card.getCardNumber();
            String last4 = number == null ? null : number.substring(Math.max(0, number.length() - 4));
            return new CardResponse(
                    card.getCardid(),
                    number,
                    last4,
                    card.getCardHolder(),
                    card.getBalance(),
                    card.getIss(),
                    card.getExp()
            );
        }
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
            UUID ownerUid,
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
                    tx.getOwner() == null ? null : tx.getOwner().getUid(),
                    tx.getAccount() == null ? null : tx.getAccount().getAccountId(),
                    tx.getCard() == null ? null : tx.getCard().getCardid()
            );
        }
    }
}
