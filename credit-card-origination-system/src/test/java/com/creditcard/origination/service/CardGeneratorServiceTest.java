package com.creditcard.origination.service;

import com.creditcard.origination.util.CardNumberValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardGeneratorServiceTest {

    private CardGeneratorService cardGeneratorService;

    @BeforeEach
    void setUp() {
        cardGeneratorService = new CardGeneratorService();
    }

    @Test
    void generateCardNumber_shouldReturnValid16DigitLuhnNumber() {
        String cardNumber1 = cardGeneratorService.generateCardNumber();
        String cardNumber2 = cardGeneratorService.generateCardNumber();

        assertEquals(16, cardNumber1.length());
        assertTrue(cardNumber1.matches("^\\d{16}$"));
        assertTrue(CardNumberValidator.isValid(cardNumber1));
        assertNotEquals(cardNumber1, cardNumber2);
    }

    @Test
    void generateCvv_shouldReturnExactly3Digits() {
        for (int i = 0; i < 50; i++) {
            String cvv = cardGeneratorService.generateCvv();
            assertEquals(3, cvv.length());
            assertTrue(cvv.matches("^\\d{3}$"));
        }
    }

    @Test
    void generateExpiryDate_shouldBeThreeYearsFromToday() {
        LocalDate expiryDate = cardGeneratorService.generateExpiryDate();
        assertEquals(LocalDate.now().plusYears(3), expiryDate);
    }
}
