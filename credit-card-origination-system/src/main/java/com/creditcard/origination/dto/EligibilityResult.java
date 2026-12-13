package com.creditcard.origination.dto;

import com.creditcard.origination.enums.CardTier;

import java.math.BigDecimal;

public record EligibilityResult(
        boolean eligible,
        String rejectionReason,
        CardTier cardTier,
        BigDecimal creditLimit
) {
}
