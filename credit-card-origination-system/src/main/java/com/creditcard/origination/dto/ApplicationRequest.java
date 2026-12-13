package com.creditcard.origination.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Credit card application submission payload")
public class ApplicationRequest {

    @Schema(description = "Applicant's full legal name", example = "Rahul Kumar", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Applicant name is required.")
    @Size(max = 150, message = "Applicant name must not exceed 150 characters.")
    private String applicantName;

    @Schema(description = "Applicant's email address", example = "rahul@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email is required.")
    @Email(message = "Email must be a valid email address.")
    @Size(max = 150, message = "Email must not exceed 150 characters.")
    private String email;

    @Schema(description = "Unique national identification number (6-30 alphanumeric characters or hyphens)", example = "123456789012", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "National ID is required.")
    @Pattern(regexp = "^[A-Za-z0-9-]{6,30}$", message = "National ID must be 6 to 30 alphanumeric characters or hyphens.")
    private String nationalId;

    @Schema(description = "Applicant's annual income", example = "65000", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Annual income is required.")
    @Positive(message = "Annual income must be greater than zero.")
    private BigDecimal annualIncome;

    @Schema(description = "Applicant's credit score (between 300 and 850)", example = "720", minimum = "300", maximum = "850", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Credit score is required.")
    @Min(value = 300, message = "Credit score must be at least 300.")
    @Max(value = 850, message = "Credit score must not exceed 850.")
    private Integer creditScore;

    public ApplicationRequest() {
    }

    public ApplicationRequest(String applicantName, String email, String nationalId, BigDecimal annualIncome, Integer creditScore) {
        this.applicantName = applicantName;
        this.email = email;
        this.nationalId = nationalId;
        this.annualIncome = annualIncome;
        this.creditScore = creditScore;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public BigDecimal getAnnualIncome() {
        return annualIncome;
    }

    public void setAnnualIncome(BigDecimal annualIncome) {
        this.annualIncome = annualIncome;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }
}
