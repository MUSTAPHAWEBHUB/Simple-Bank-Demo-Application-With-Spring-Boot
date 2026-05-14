package com.bank.repository;

import com.bank.entity.Account;
import com.bank.entity.Card;
import com.bank.entity.Transaction;
import com.bank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findAllByOwner(User owner);
    List<Transaction> findAllByAccount(Account account);
    List<Transaction> findAllByCard(Card card);
}
