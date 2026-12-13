package com.creditcard.origination.service;

import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.entity.Application;
import com.creditcard.origination.entity.VirtualCard;
import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.exception.DuplicateApplicationException;
import com.creditcard.origination.exception.InvalidActivationException;
import com.creditcard.origination.exception.ResourceNotFoundException;
import com.creditcard.origination.repository.VirtualCardRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.regex.Pattern;

@Service
public class VirtualCardService {

    private static final int MAX_CARD_GENERATION_ATTEMPTS = 10;
    private static final Pattern FOUR_DIGIT_PIN_PATTERN = Pattern.compile("^\\d{4}$");

    private final VirtualCardRepository virtualCardRepository;
    private final CardGeneratorService cardGeneratorService;
    private final PasswordEncoder passwordEncoder;

    public VirtualCardService(
            VirtualCardRepository virtualCardRepository,
            CardGeneratorService cardGeneratorService,
            PasswordEncoder passwordEncoder
    ) {
        this.virtualCardRepository = virtualCardRepository;
        this.cardGeneratorService = cardGeneratorService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public VirtualCardResponse createVirtualCard(Application application, CardTier cardTier, BigDecimal creditLimit) {
        if (application == null || application.getStatus() != ApplicationStatus.APPROVED) {
            throw new IllegalStateException("Virtual card can only be generated for an approved application.");
        }

        if (virtualCardRepository.findByApplication(application).isPresent()) {
            throw new DuplicateApplicationException("A virtual card has already been issued for this application.");
        }

        String uniqueCardNumber = generateUniqueCardNumber();
        // Generate transient 3-digit CVV at issuance without persisting or logging it
        cardGeneratorService.generateCvv();

        VirtualCard virtualCard = new VirtualCard();
        virtualCard.setApplication(application);
        virtualCard.setCardNumber(uniqueCardNumber);
        virtualCard.setExpiryDate(cardGeneratorService.generateExpiryDate());
        virtualCard.setCardTier(cardTier);
        virtualCard.setCreditLimit(creditLimit);
        virtualCard.setActive(false);

        VirtualCard savedCard = virtualCardRepository.save(virtualCard);
        return mapToResponse(savedCard);
    }

    @Transactional
    public VirtualCardResponse activateCard(Long cardId, String pin) {
        if (pin == null || !FOUR_DIGIT_PIN_PATTERN.matcher(pin).matches()) {
            throw new InvalidActivationException("PIN must be exactly 4 digits.", HttpStatus.BAD_REQUEST);
        }

        VirtualCard virtualCard = virtualCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Virtual card not found with ID: " + cardId));

        if (virtualCard.isActive()) {
            throw new InvalidActivationException("Virtual card is already active.", HttpStatus.CONFLICT);
        }

        String hashedPin = passwordEncoder.encode(pin);
        virtualCard.setPinHash(hashedPin);
        virtualCard.setActive(true);

        VirtualCard updatedCard = virtualCardRepository.save(virtualCard);
        return mapToResponse(updatedCard);
    }

    private String generateUniqueCardNumber() {
        for (int attempt = 0; attempt < MAX_CARD_GENERATION_ATTEMPTS; attempt++) {
            String candidate = cardGeneratorService.generateCardNumber();
            if (!virtualCardRepository.existsByCardNumber(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique virtual card number after multiple attempts.");
    }

    private VirtualCardResponse mapToResponse(VirtualCard card) {
        return new VirtualCardResponse(
                card.getId(),
                card.getCardNumber(),
                card.getCardTier(),
                card.getCreditLimit(),
                card.getExpiryDate(),
                card.isActive()
        );
    }
}
