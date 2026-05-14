package com.bank.service;

import com.bank.entity.Account;
import com.bank.entity.Card;
import com.bank.entity.Transaction;
import com.bank.entity.User;
import com.bank.entity.Status;
import com.bank.entity.Type;
import com.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction createTransaction(
            BigDecimal amount,
            BigDecimal txFee,
            User owner,
            String sender,
            String receiver,
            Status status,
            Type type,
            Account account,
            Card card
    ) {
        Transaction transaction = Transaction.builder()
                .amount(amount)
                .txFee(txFee != null ? txFee : BigDecimal.ZERO)
                .owner(owner)
                .sender(sender)
                .receiver(receiver)
                .status(status)
                .type(type)
                .account(account)
                .card(card)
                .build();
        
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionsByUser(User user) {
        return transactionRepository.findAllByOwner(user);
    }

    public List<Transaction> getTransactionsByAccount(Account account) {
        return transactionRepository.findAllByAccount(account);
    }

    public List<Transaction> getTransactionsByCard(Card card) {
        return transactionRepository.findAllByCard(card);
    }
}
