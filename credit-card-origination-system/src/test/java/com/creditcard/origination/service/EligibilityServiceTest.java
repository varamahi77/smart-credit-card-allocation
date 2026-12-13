package com.creditcard.origination.service;

import com.creditcard.origination.dto.EligibilityResult;
import com.creditcard.origination.enums.CardTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EligibilityServiceTest {

    private EligibilityService eligibilityService;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();
    }

    @Test
    void assessEligibility_creditScoreBelow600_shouldBeRejected() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("50000"), 599);

        assertFalse(result.eligible());
        assertEquals(EligibilityService.CREDIT_SCORE_REJECTION_REASON, result.rejectionReason());
        assertNull(result.cardTier());
        assertNull(result.creditLimit());
    }

    @Test
    void assessEligibility_creditScoreExactly600WithQualifyingIncome_shouldBeApproved() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("50000"), 600);

        assertTrue(result.eligible());
        assertNull(result.rejectionReason());
        assertEquals(CardTier.STANDARD, result.cardTier());
        assertEquals(new BigDecimal("3000"), result.creditLimit());
    }

    @Test
    void assessEligibility_annualIncomeBelow20000_shouldBeRejected() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("19999.99"), 720);

        assertFalse(result.eligible());
        assertEquals(EligibilityService.ANNUAL_INCOME_REJECTION_REASON, result.rejectionReason());
        assertNull(result.cardTier());
        assertNull(result.creditLimit());
    }

    @Test
    void assessEligibility_annualIncomeExactly20000WithQualifyingScore_shouldBeApproved() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("20000"), 650);

        assertTrue(result.eligible());
        assertNull(result.rejectionReason());
        assertEquals(CardTier.STANDARD, result.cardTier());
        assertEquals(new BigDecimal("3000"), result.creditLimit());
    }

    @Test
    void assessEligibility_bothConditionsFail_shouldIncludeBothRejectionReasons() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("15000"), 520);

        assertFalse(result.eligible());
        assertTrue(result.rejectionReason().contains(EligibilityService.CREDIT_SCORE_REJECTION_REASON));
        assertTrue(result.rejectionReason().contains(EligibilityService.ANNUAL_INCOME_REJECTION_REASON));
        assertNull(result.cardTier());
        assertNull(result.creditLimit());
    }

    @Test
    void assessEligibility_incomeBelow80000_shouldAssignStandardTierAnd3000Limit() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("79999"), 700);

        assertTrue(result.eligible());
        assertEquals(CardTier.STANDARD, result.cardTier());
        assertEquals(new BigDecimal("3000"), result.creditLimit());
    }

    @Test
    void assessEligibility_incomeExactly80000_shouldAssignPremiumTierAnd10000Limit() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("80000"), 700);

        assertTrue(result.eligible());
        assertEquals(CardTier.PREMIUM, result.cardTier());
        assertEquals(new BigDecimal("10000"), result.creditLimit());
    }

    @Test
    void assessEligibility_incomeAbove80000_shouldAssignPremiumTierAnd10000Limit() {
        EligibilityResult result = eligibilityService.assessEligibility(new BigDecimal("125000"), 780);

        assertTrue(result.eligible());
        assertEquals(CardTier.PREMIUM, result.cardTier());
        assertEquals(new BigDecimal("10000"), result.creditLimit());
    }
}
