package com.bank.controller;

import com.bank.entity.Card;
import com.bank.entity.User;
import com.bank.repository.UserRepository;
import com.bank.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<CardResponse> createCard(Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        Card created = cardService.createCard(user);
        return ResponseEntity.status(201).body(CardResponse.from(created));
    }

    @GetMapping
    public ResponseEntity<List<CardResponse>> getUserCards(Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        List<CardResponse> cards = cardService.getCardsByUser(user).stream()
                .map(CardResponse::from)
                .toList();
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardid}")
    public ResponseEntity<CardResponse> getCard(@PathVariable UUID cardid, Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        return ResponseEntity.ok(CardResponse.from(cardService.getCardById(cardid, user)));
    }

    @DeleteMapping("/{cardid}")
    public ResponseEntity<Void> deleteCard(@PathVariable UUID cardid, Authentication authentication) {
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        cardService.deleteCard(cardid, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/credit")
    public ResponseEntity<CardResponse> credit(@RequestBody Map<String, Object> request, Authentication authentication) {
        String cardNumber = (String) request.get("cardNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        return ResponseEntity.ok(CardResponse.from(cardService.credit(user, cardNumber, amount)));
    }

    @PostMapping("/debit")
    public ResponseEntity<CardResponse> debit(@RequestBody Map<String, Object> request, Authentication authentication) {
        String cardNumber = (String) request.get("cardNumber");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        User user = userRepository.findByUsernameIgnoreCase(authentication.getName());
        return ResponseEntity.ok(CardResponse.from(cardService.debit(user, cardNumber, amount)));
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
}
