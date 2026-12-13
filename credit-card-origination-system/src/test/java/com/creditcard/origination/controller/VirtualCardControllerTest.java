package com.creditcard.origination.controller;

import com.creditcard.origination.config.SecurityConfig;
import com.creditcard.origination.dto.CardActivationRequest;
import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.exception.GlobalExceptionHandler;
import com.creditcard.origination.exception.InvalidActivationException;
import com.creditcard.origination.exception.ResourceNotFoundException;
import com.creditcard.origination.service.VirtualCardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VirtualCardController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class VirtualCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VirtualCardService virtualCardService;

    @Test
    void activateCard_validPin_returnsOkWithActiveCard() throws Exception {
        CardActivationRequest request = new CardActivationRequest("1234");
        VirtualCardResponse cardResponse = new VirtualCardResponse(
                1L,
                "4532781290345612",
                CardTier.STANDARD,
                new BigDecimal("3000"),
                LocalDate.of(2029, 12, 13),
                true
        );

        when(virtualCardService.activateCard(1L, "1234")).thenReturn(cardResponse);

        mockMvc.perform(post("/api/cards/1/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Virtual card activated successfully."))
                .andExpect(jsonPath("$.data.cardId").value(1))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void activateCard_invalidPin_returnsBadRequest() throws Exception {
        CardActivationRequest request = new CardActivationRequest("12ab");

        mockMvc.perform(post("/api/cards/1/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message", containsString("PIN must be exactly 4 digits.")));

        verifyNoInteractions(virtualCardService);
    }

    @Test
    void activateCard_nonExistingCard_returnsNotFound() throws Exception {
        CardActivationRequest request = new CardActivationRequest("1234");
        when(virtualCardService.activateCard(99L, "1234"))
                .thenThrow(new ResourceNotFoundException("Virtual card not found with ID: 99"));

        mockMvc.perform(post("/api/cards/99/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Virtual card not found with ID: 99"));
    }

    @Test
    void activateCard_alreadyActiveCard_returnsConflict() throws Exception {
        CardActivationRequest request = new CardActivationRequest("1234");
        when(virtualCardService.activateCard(1L, "1234"))
                .thenThrow(new InvalidActivationException("Virtual card is already active.", HttpStatus.CONFLICT));

        mockMvc.perform(post("/api/cards/1/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Virtual card is already active."));
    }
}
