package com.creditcard.origination.service;

import com.creditcard.origination.dto.ApplicationRequest;
import com.creditcard.origination.dto.ApplicationResponse;
import com.creditcard.origination.dto.EligibilityResult;
import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.entity.Application;
import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.exception.DuplicateApplicationException;
import com.creditcard.origination.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private static final String DUPLICATE_APPROVED_MESSAGE =
            "An approved credit card application already exists for this national ID.";

    private final ApplicationRepository applicationRepository;
    private final EligibilityService eligibilityService;
    private final VirtualCardService virtualCardService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            EligibilityService eligibilityService,
            VirtualCardService virtualCardService
    ) {
        this.applicationRepository = applicationRepository;
        this.eligibilityService = eligibilityService;
        this.virtualCardService = virtualCardService;
    }

    @Transactional
    public ApplicationResponse submitApplication(ApplicationRequest request) {
        String normalizedNationalId = request.getNationalId().trim();

        if (applicationRepository.existsByNationalIdAndStatus(normalizedNationalId, ApplicationStatus.APPROVED)) {
            throw new DuplicateApplicationException(DUPLICATE_APPROVED_MESSAGE);
        }

        EligibilityResult eligibilityResult = eligibilityService.assessEligibility(
                request.getAnnualIncome(),
                request.getCreditScore()
        );

        Application application = new Application();
        application.setApplicantName(request.getApplicantName().trim());
        application.setEmail(request.getEmail().trim());
        application.setNationalId(normalizedNationalId);
        application.setAnnualIncome(request.getAnnualIncome());
        application.setCreditScore(request.getCreditScore());

        if (eligibilityResult.eligible()) {
            application.setStatus(ApplicationStatus.APPROVED);
            Application savedApplication = applicationRepository.save(application);
            VirtualCardResponse issuedCard = virtualCardService.createVirtualCard(
                    savedApplication,
                    eligibilityResult.cardTier(),
                    eligibilityResult.creditLimit()
            );
            return ApplicationResponse.approved(
                    savedApplication.getId(),
                    savedApplication.getApplicantName(),
                    issuedCard
            );
        }

        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectionReason(eligibilityResult.rejectionReason());
        Application savedApplication = applicationRepository.save(application);
        return ApplicationResponse.rejected(
                savedApplication.getId(),
                savedApplication.getApplicantName(),
                savedApplication.getRejectionReason()
        );
    }
}
