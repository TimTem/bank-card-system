package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CardDto createCard(UUID userId, CardDto cardDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        Card newCard = new Card();
        newCard.setCardNumber(generateCardNumber());
        newCard.setBalance(new BigDecimal("0.00"));
        newCard.setExpiryDate(LocalDate.now().plusYears(5));
        newCard.setStatus(CardStatus.ACTIVE);
        newCard.setOwner(user);

        Card savedCard = cardRepository.save(newCard);
        return convertToDto(savedCard);
    }

    public List<CardDto> getCardsByUserId(UUID userId) {
        List<Card> cards = cardRepository.findByOwnerId(userId);
        return cards.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardDto blockCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + cardId));

        card.setStatus(CardStatus.BLOCKED);
        Card updatedCard = cardRepository.save(card);
        return convertToDto(updatedCard);
    }

    private CardDto convertToDto(Card card) {
        return new CardDto(
                card.getId(),
                card.getCardNumber(),
                card.getBalance(),
                card.getExpiryDate(),
                card.getStatus()
        );
    }

    private String generateCardNumber() {
        return UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16);
    }
}