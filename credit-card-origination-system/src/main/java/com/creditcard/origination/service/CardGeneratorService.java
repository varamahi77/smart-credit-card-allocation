package com.creditcard.origination.service;

import com.creditcard.origination.util.CardNumberValidator;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;

@Service
public class CardGeneratorService {

    private static final int CARD_EXPIRY_YEARS = 3;
    private static final int CARD_PREFIX_DIGITS = 15;
    private static final int CVV_BOUND = 1000;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateCardNumber() {
        StringBuilder first15 = new StringBuilder(CARD_PREFIX_DIGITS);
        for (int i = 0; i < CARD_PREFIX_DIGITS; i++) {
            first15.append(secureRandom.nextInt(10));
        }
        int checkDigit = CardNumberValidator.calculateLuhnCheckDigit(first15.toString());
        return first15.append(checkDigit).toString();
    }

    public String generateCvv() {
        return String.format("%03d", secureRandom.nextInt(CVV_BOUND));
    }

    public LocalDate generateExpiryDate() {
        return LocalDate.now().plusYears(CARD_EXPIRY_YEARS);
    }
}
