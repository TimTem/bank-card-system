package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.service.CardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/create/{userId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CardDto> createCard(@PathVariable UUID userId, @RequestBody CardDto cardDto) {
        CardDto createdCard = cardService.createCard(userId, cardDto);
        return ResponseEntity.ok(createdCard);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('USER') or hasAuthority('ADMIN')")
    public ResponseEntity<List<CardDto>> getCardsByUserId(@PathVariable UUID userId, Authentication authentication) {
        if (!authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) {
            UUID authenticatedUserId = UUID.fromString(authentication.getName());
            if (!authenticatedUserId.equals(userId)) {
                return ResponseEntity.status(403).build();
            }
        }

        List<CardDto> cards = cardService.getCardsByUserId(userId);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/block/{cardId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CardDto> blockCard(@PathVariable UUID cardId) {
        CardDto updatedCard = cardService.blockCard(cardId);
        return ResponseEntity.ok(updatedCard);
    }
}