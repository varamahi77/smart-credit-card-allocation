package com.creditcard.origination.service;

import com.creditcard.origination.dto.ApplicationRequest;
import com.creditcard.origination.dto.ApplicationResponse;
import com.creditcard.origination.dto.EligibilityResult;
import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.entity.Application;
import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.exception.DuplicateApplicationException;
import com.creditcard.origination.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private EligibilityService eligibilityService;

    @Mock
    private VirtualCardService virtualCardService;

    @InjectMocks
    private ApplicationService applicationService;

    private ApplicationRequest eligibleRequest;

    @BeforeEach
    void setUp() {
        eligibleRequest = new ApplicationRequest(
                "Rahul Kumar",
                "rahul@example.com",
                "123456789012",
                new BigDecimal("65000"),
                720
        );
    }

    @Test
    void submitApplication_eligibleApplicant_shouldApproveAndGenerateVirtualCard() {
        when(applicationRepository.existsByNationalIdAndStatus("123456789012", ApplicationStatus.APPROVED))
                .thenReturn(false);
        when(eligibilityService.assessEligibility(new BigDecimal("65000"), 720))
                .thenReturn(new EligibilityResult(true, null, CardTier.STANDARD, new BigDecimal("3000")));

        Application savedEntity = new Application();
        savedEntity.setId(1L);
        savedEntity.setApplicantName("Rahul Kumar");
        savedEntity.setStatus(ApplicationStatus.APPROVED);
        when(applicationRepository.save(any(Application.class))).thenReturn(savedEntity);

        VirtualCardResponse generatedCard = new VirtualCardResponse(
                10L,
                "4532781290345612",
                CardTier.STANDARD,
                new BigDecimal("3000"),
                LocalDate.now().plusYears(3),
                false
        );
        when(virtualCardService.createVirtualCard(savedEntity, CardTier.STANDARD, new BigDecimal("3000")))
                .thenReturn(generatedCard);

        ApplicationResponse response = applicationService.submitApplication(eligibleRequest);

        assertEquals(1L, response.getApplicationId());
        assertEquals("Rahul Kumar", response.getApplicantName());
        assertEquals(ApplicationStatus.APPROVED, response.getStatus());
        assertNull(response.getRejectionReason());
        assertNotNull(response.getCard());
        assertEquals(10L, response.getCard().getCardId());
        assertFalse(response.getCard().isActive());

        ArgumentCaptor<Application> applicationCaptor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).save(applicationCaptor.capture());
        Application persisted = applicationCaptor.getValue();
        assertEquals(ApplicationStatus.APPROVED, persisted.getStatus());
        assertEquals("123456789012", persisted.getNationalId());
        assertEquals("rahul@example.com", persisted.getEmail());

        verify(virtualCardService).createVirtualCard(savedEntity, CardTier.STANDARD, new BigDecimal("3000"));
    }

    @Test
    void submitApplication_ineligibleApplicant_shouldRejectAndNotGenerateVirtualCard() {
        ApplicationRequest ineligibleRequest = new ApplicationRequest(
                "Rahul Kumar",
                "rahul@example.com",
                "123456789012",
                new BigDecimal("65000"),
                550
        );

        when(applicationRepository.existsByNationalIdAndStatus("123456789012", ApplicationStatus.APPROVED))
                .thenReturn(false);
        when(eligibilityService.assessEligibility(new BigDecimal("65000"), 550))
                .thenReturn(new EligibilityResult(
                        false,
                        EligibilityService.CREDIT_SCORE_REJECTION_REASON,
                        null,
                        null
                ));

        Application savedEntity = new Application();
        savedEntity.setId(2L);
        savedEntity.setApplicantName("Rahul Kumar");
        savedEntity.setStatus(ApplicationStatus.REJECTED);
        savedEntity.setRejectionReason(EligibilityService.CREDIT_SCORE_REJECTION_REASON);
        when(applicationRepository.save(any(Application.class))).thenReturn(savedEntity);

        ApplicationResponse response = applicationService.submitApplication(ineligibleRequest);

        assertEquals(2L, response.getApplicationId());
        assertEquals(ApplicationStatus.REJECTED, response.getStatus());
        assertEquals(EligibilityService.CREDIT_SCORE_REJECTION_REASON, response.getRejectionReason());
        assertNull(response.getCard());

        ArgumentCaptor<Application> applicationCaptor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).save(applicationCaptor.capture());
        assertEquals(ApplicationStatus.REJECTED, applicationCaptor.getValue().getStatus());
        assertEquals(EligibilityService.CREDIT_SCORE_REJECTION_REASON, applicationCaptor.getValue().getRejectionReason());

        verifyNoInteractions(virtualCardService);
    }

    @Test
    void submitApplication_existingApprovedNationalId_shouldThrowDuplicateApplicationException() {
        when(applicationRepository.existsByNationalIdAndStatus("123456789012", ApplicationStatus.APPROVED))
                .thenReturn(true);

        DuplicateApplicationException exception = assertThrows(
                DuplicateApplicationException.class,
                () -> applicationService.submitApplication(eligibleRequest)
        );

        assertEquals("An approved credit card application already exists for this national ID.", exception.getMessage());
        verify(applicationRepository, never()).save(any(Application.class));
        verifyNoInteractions(eligibilityService, virtualCardService);
    }
}
