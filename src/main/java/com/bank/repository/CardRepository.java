package com.bank.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.entity.Card;
import com.bank.entity.User;

public interface CardRepository extends JpaRepository<Card, UUID> {
    Optional<Card> findByCardNumber(String cardNumber);
    List<Card> findAllByOwner(User owner);
    boolean existsByCardNumber(String cardNumber);
    long countByOwner(User owner);
}
