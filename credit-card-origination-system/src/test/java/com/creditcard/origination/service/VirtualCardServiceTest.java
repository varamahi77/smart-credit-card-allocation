package com.creditcard.origination.service;

import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.entity.VirtualCard;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.exception.InvalidActivationException;
import com.creditcard.origination.exception.ResourceNotFoundException;
import com.creditcard.origination.repository.VirtualCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VirtualCardServiceTest {

    @Mock
    private VirtualCardRepository virtualCardRepository;

    @Mock
    private CardGeneratorService cardGeneratorService;

    private PasswordEncoder passwordEncoder;
    private VirtualCardService virtualCardService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        virtualCardService = new VirtualCardService(virtualCardRepository, cardGeneratorService, passwordEncoder);
    }

    @Test
    void activateCard_validPin_shouldActivateAndStoreBCryptHashOnly() {
        VirtualCard inactiveCard = buildVirtualCard(1L, false);
        when(virtualCardRepository.findById(1L)).thenReturn(Optional.of(inactiveCard));
        when(virtualCardRepository.save(any(VirtualCard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VirtualCardResponse response = virtualCardService.activateCard(1L, "1234");

        assertEquals(1L, response.getCardId());
        assertTrue(response.isActive());

        ArgumentCaptor<VirtualCard> cardCaptor = ArgumentCaptor.forClass(VirtualCard.class);
        verify(virtualCardRepository).save(cardCaptor.capture());
        VirtualCard savedCard = cardCaptor.getValue();

        assertTrue(savedCard.isActive());
        assertNotNull(savedCard.getPinHash());
        assertNotEquals("1234", savedCard.getPinHash());
        assertTrue(savedCard.getPinHash().startsWith("$2"));
        assertTrue(passwordEncoder.matches("1234", savedCard.getPinHash()));
    }

    @Test
    void activateCard_invalidPinFormat_shouldThrowInvalidActivationException() {
        InvalidActivationException exception = assertThrows(
                InvalidActivationException.class,
                () -> virtualCardService.activateCard(1L, "12a4")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verifyNoInteractions(virtualCardRepository);
    }

    @Test
    void activateCard_shortPin_shouldThrowInvalidActivationException() {
        InvalidActivationException exception = assertThrows(
                InvalidActivationException.class,
                () -> virtualCardService.activateCard(1L, "123")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verifyNoInteractions(virtualCardRepository);
    }

    @Test
    void activateCard_nonExistingCard_shouldThrowResourceNotFoundException() {
        when(virtualCardRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> virtualCardService.activateCard(999L, "1234")
        );

        assertEquals("Virtual card not found with ID: 999", exception.getMessage());
        verify(virtualCardRepository, never()).save(any(VirtualCard.class));
    }

    @Test
    void activateCard_alreadyActiveCard_shouldThrowConflictException() {
        VirtualCard activeCard = buildVirtualCard(1L, true);
        when(virtualCardRepository.findById(1L)).thenReturn(Optional.of(activeCard));

        InvalidActivationException exception = assertThrows(
                InvalidActivationException.class,
                () -> virtualCardService.activateCard(1L, "1234")
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("Virtual card is already active.", exception.getMessage());
        verify(virtualCardRepository, never()).save(any(VirtualCard.class));
    }

    private VirtualCard buildVirtualCard(Long id, boolean active) {
        VirtualCard card = new VirtualCard();
        card.setId(id);
        card.setCardNumber("4532781290345612");
        card.setCardTier(CardTier.STANDARD);
        card.setCreditLimit(new BigDecimal("3000"));
        card.setExpiryDate(LocalDate.now().plusYears(3));
        card.setActive(active);
        return card;
    }
}
