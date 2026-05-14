package com.bank.service;

import com.bank.entity.Card;
import com.bank.entity.Status;
import com.bank.entity.Type;
import com.bank.entity.User;
import com.bank.repository.CardRepository;
import com.bank.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final TransactionService transactionService;
    private final RandomUtil randomUtil;
    private static final int MAX_CARDS_PER_USER = 2;

    @Transactional
    public Card createCard(User owner) {
        if (owner == null || owner.getUid() == null) {
            throw new IllegalArgumentException("owner is required");
        }
        if (cardRepository.countByOwner(owner) >= MAX_CARDS_PER_USER) {
            throw new IllegalArgumentException("Card limit reached (max " + MAX_CARDS_PER_USER + ")");
        }

        String cardNumber;
        do {
            cardNumber = randomUtil.generateNumericString(16);
        } while (cardRepository.existsByCardNumber(cardNumber));

        Card card = Card.builder()
                .cardNumber(cardNumber)
                .cardHolder(owner.getFirstname() + " " + owner.getLastname())
                .balance(BigDecimal.ZERO)
                .iss(LocalDate.now())
                .exp(LocalDate.now().plusYears(4))
                .cvv(randomUtil.generateNumericString(3))
                .pin(randomUtil.generateNumericString(4))
                .owner(owner)
                .build();

        return cardRepository.save(card);
    }

    @Transactional
    public Card credit(User owner, String cardNumber, BigDecimal amount) {
        if (owner == null || owner.getUid() == null) {
            throw new IllegalArgumentException("owner is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        validateOwner(card, owner);

        card.setBalance(card.getBalance().add(amount));
        Card savedCard = cardRepository.save(card);

        transactionService.createTransaction(
                amount,
                BigDecimal.ZERO,
                card.getOwner(),
                "EXTERNAL",
                card.getCardNumber(),
                Status.COMPLETED,
                Type.DEPOSIT,
                null,
                card
        );

        return savedCard;
    }

    @Transactional
    public Card debit(User owner, String cardNumber, BigDecimal amount) {
        if (owner == null || owner.getUid() == null) {
            throw new IllegalArgumentException("owner is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        validateOwner(card, owner);

        if (card.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        card.setBalance(card.getBalance().subtract(amount));
        Card savedCard = cardRepository.save(card);

        transactionService.createTransaction(
                amount,
                BigDecimal.ZERO,
                card.getOwner(),
                card.getCardNumber(),
                "EXTERNAL",
                Status.COMPLETED,
                Type.WITHDRAWAL,
                null,
                card
        );

        return savedCard;
    }

    public List<Card> getCardsByUser(User user) {
        return cardRepository.findAllByOwner(user);
    }

    public Card getCardById(UUID cardId, User owner) {
        if (cardId == null) {
            throw new IllegalArgumentException("cardId is required");
        }
        if (owner == null || owner.getUid() == null) {
            throw new IllegalArgumentException("owner is required");
        }
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        validateOwner(card, owner);
        return card;
    }

    @Transactional
    public void deleteCard(UUID cardId, User owner) {
        Card card = getCardById(cardId, owner);
        cardRepository.delete(card);
    }

    private static void validateOwner(Card card, User owner) {
        if (card == null || card.getOwner() == null || card.getOwner().getUid() == null) {
            throw new IllegalArgumentException("Card owner is missing");
        }
        if (!card.getOwner().getUid().equals(owner.getUid())) {
            throw new IllegalArgumentException("Card does not belong to current user");
        }
    }
}
