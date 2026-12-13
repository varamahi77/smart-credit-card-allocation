package com.creditcard.origination.dto;

import com.creditcard.origination.enums.CardTier;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Virtual credit card details (sensitive fields like PIN hash and CVV are never exposed)")
public class VirtualCardResponse {

    @Schema(description = "Unique virtual card identifier", example = "1")
    private Long cardId;

    @Schema(description = "16-digit virtual card number", example = "4532781290345612")
    private String cardNumber;

    @Schema(description = "Assigned card tier", example = "STANDARD")
    private CardTier cardTier;

    @Schema(description = "Assigned credit limit", example = "3000")
    private BigDecimal creditLimit;

    @Schema(description = "Card expiry date (3 years from issuance)", example = "2029-12-13")
    private LocalDate expiryDate;

    @Schema(description = "Whether the virtual card has been activated", example = "false")
    private boolean active;

    public VirtualCardResponse() {
    }

    public VirtualCardResponse(Long cardId, String cardNumber, CardTier cardTier, BigDecimal creditLimit, LocalDate expiryDate, boolean active) {
        this.cardId = cardId;
        this.cardNumber = cardNumber;
        this.cardTier = cardTier;
        this.creditLimit = creditLimit;
        this.expiryDate = expiryDate;
        this.active = active;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public CardTier getCardTier() {
        return cardTier;
    }

    public void setCardTier(CardTier cardTier) {
        this.cardTier = cardTier;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
