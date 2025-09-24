package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CardDto {
    private UUID id;
    private String cardNumber;
    private BigDecimal balance;
    private LocalDate expiryDate;
    private CardStatus status;
}