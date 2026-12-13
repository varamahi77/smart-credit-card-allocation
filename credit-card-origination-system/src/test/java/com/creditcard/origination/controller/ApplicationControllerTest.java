package com.creditcard.origination.controller;

import com.creditcard.origination.config.SecurityConfig;
import com.creditcard.origination.dto.ApplicationRequest;
import com.creditcard.origination.dto.ApplicationResponse;
import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.exception.DuplicateApplicationException;
import com.creditcard.origination.exception.GlobalExceptionHandler;
import com.creditcard.origination.service.ApplicationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApplicationController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ApplicationService applicationService;

    @Test
    void submitApplication_approved_returnsCreatedWithCardDetails() throws Exception {
        ApplicationRequest request = new ApplicationRequest(
                "Rahul Kumar",
                "rahul@example.com",
                "123456789012",
                new BigDecimal("65000"),
                720
        );

        VirtualCardResponse cardResponse = new VirtualCardResponse(
                1L,
                "4532781290345612",
                CardTier.STANDARD,
                new BigDecimal("3000"),
                LocalDate.of(2029, 12, 13),
                false
        );
        ApplicationResponse appResponse = ApplicationResponse.approved(1L, "Rahul Kumar", cardResponse);

        when(applicationService.submitApplication(any(ApplicationRequest.class))).thenReturn(appResponse);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Application approved and virtual card generated successfully."))
                .andExpect(jsonPath("$.data.applicationId").value(1))
                .andExpect(jsonPath("$.data.applicantName").value("Rahul Kumar"))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.card.cardId").value(1))
                .andExpect(jsonPath("$.data.card.cardNumber").value("4532781290345612"))
                .andExpect(jsonPath("$.data.card.cardTier").value("STANDARD"))
                .andExpect(jsonPath("$.data.card.creditLimit").value(3000))
                .andExpect(jsonPath("$.data.card.active").value(false));
    }

    @Test
    void submitApplication_rejected_returnsCreatedWithRejectionReason() throws Exception {
        ApplicationRequest request = new ApplicationRequest(
                "Rahul Kumar",
                "rahul@example.com",
                "123456789012",
                new BigDecimal("65000"),
                550
        );

        ApplicationResponse appResponse = ApplicationResponse.rejected(
                2L,
                "Rahul Kumar",
                "Credit score is below the minimum required score of 600."
        );

        when(applicationService.submitApplication(any(ApplicationRequest.class))).thenReturn(appResponse);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Application rejected."))
                .andExpect(jsonPath("$.data.applicationId").value(2))
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.rejectionReason").value("Credit score is below the minimum required score of 600."))
                .andExpect(jsonPath("$.data.card").doesNotExist());
    }

    @Test
    void submitApplication_invalidInput_returnsBadRequest() throws Exception {
        ApplicationRequest invalidRequest = new ApplicationRequest(
                "",
                "invalid-email",
                "12",
                new BigDecimal("-500"),
                250
        );

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message", containsString("Validation failed")))
                .andExpect(jsonPath("$.data").doesNotExist());

        verifyNoInteractions(applicationService);
    }

    @Test
    void submitApplication_duplicateApprovedNationalId_returnsConflict() throws Exception {
        ApplicationRequest request = new ApplicationRequest(
                "Rahul Kumar",
                "rahul@example.com",
                "123456789012",
                new BigDecimal("65000"),
                720
        );

        when(applicationService.submitApplication(any(ApplicationRequest.class)))
                .thenThrow(new DuplicateApplicationException("An approved credit card application already exists for this national ID."));

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("An approved credit card application already exists for this national ID."))
                .andExpect(jsonPath("$.data").doesNotExist());
    }
}
