package com.creditcard.origination.service;

import com.creditcard.origination.dto.EligibilityResult;
import com.creditcard.origination.enums.CardTier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class EligibilityService {

    public static final int MINIMUM_CREDIT_SCORE = 600;
    public static final BigDecimal MINIMUM_ANNUAL_INCOME = new BigDecimal("20000");
    public static final BigDecimal PREMIUM_INCOME_THRESHOLD = new BigDecimal("80000");
    public static final BigDecimal STANDARD_CREDIT_LIMIT = new BigDecimal("3000");
    public static final BigDecimal PREMIUM_CREDIT_LIMIT = new BigDecimal("10000");

    public static final String CREDIT_SCORE_REJECTION_REASON =
            "Credit score is below the minimum required score of 600.";
    public static final String ANNUAL_INCOME_REJECTION_REASON =
            "Annual income is below the minimum required income of 20000.";

    public EligibilityResult assessEligibility(BigDecimal annualIncome, Integer creditScore) {
        List<String> rejectionReasons = new ArrayList<>();

        if (creditScore == null || creditScore < MINIMUM_CREDIT_SCORE) {
            rejectionReasons.add(CREDIT_SCORE_REJECTION_REASON);
        }

        if (annualIncome == null || annualIncome.compareTo(MINIMUM_ANNUAL_INCOME) < 0) {
            rejectionReasons.add(ANNUAL_INCOME_REJECTION_REASON);
        }

        if (!rejectionReasons.isEmpty()) {
            return new EligibilityResult(false, String.join(" ", rejectionReasons), null, null);
        }

        CardTier cardTier = determineCardTier(annualIncome);
        BigDecimal creditLimit = determineCreditLimit(cardTier);
        return new EligibilityResult(true, null, cardTier, creditLimit);
    }

    public CardTier determineCardTier(BigDecimal annualIncome) {
        if (annualIncome.compareTo(PREMIUM_INCOME_THRESHOLD) >= 0) {
            return CardTier.PREMIUM;
        }
        return CardTier.STANDARD;
    }

    public BigDecimal determineCreditLimit(CardTier cardTier) {
        return cardTier == CardTier.PREMIUM ? PREMIUM_CREDIT_LIMIT : STANDARD_CREDIT_LIMIT;
    }
}
