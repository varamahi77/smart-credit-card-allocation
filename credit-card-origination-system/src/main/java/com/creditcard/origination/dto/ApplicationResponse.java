package com.creditcard.origination.dto;

import com.creditcard.origination.enums.ApplicationStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Credit card application decision and virtual card issuance details")
public class ApplicationResponse {

    @Schema(description = "Unique application identifier", example = "1")
    private Long applicationId;

    @Schema(description = "Applicant's full name", example = "Rahul Kumar")
    private String applicantName;

    @Schema(description = "Application decision status", example = "APPROVED")
    private ApplicationStatus status;

    @Schema(description = "Reason for rejection (present only when rejected)", example = "Credit score is below the minimum required score of 600.")
    private String rejectionReason;

    @Schema(description = "Issued virtual card details (present only when approved)")
    private VirtualCardResponse card;

    public ApplicationResponse() {
    }

    public ApplicationResponse(Long applicationId, String applicantName, ApplicationStatus status, String rejectionReason, VirtualCardResponse card) {
        this.applicationId = applicationId;
        this.applicantName = applicantName;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.card = card;
    }

    public static ApplicationResponse approved(Long applicationId, String applicantName, VirtualCardResponse card) {
        return new ApplicationResponse(applicationId, applicantName, ApplicationStatus.APPROVED, null, card);
    }

    public static ApplicationResponse rejected(Long applicationId, String applicantName, String rejectionReason) {
        return new ApplicationResponse(applicationId, applicantName, ApplicationStatus.REJECTED, rejectionReason, null);
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public VirtualCardResponse getCard() {
        return card;
    }

    public void setCard(VirtualCardResponse card) {
        this.card = card;
    }
}
