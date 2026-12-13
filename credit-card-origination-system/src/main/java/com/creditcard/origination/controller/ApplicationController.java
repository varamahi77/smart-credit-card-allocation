package com.creditcard.origination.controller;

import com.creditcard.origination.dto.ApiResponse;
import com.creditcard.origination.dto.ApplicationRequest;
import com.creditcard.origination.dto.ApplicationResponse;
import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Credit Card Applications", description = "Endpoints for submitting and evaluating credit card applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Submit a new credit card application",
            description = "Validates applicant details, checks for duplicate approved applications by national ID, assesses eligibility rules (credit score >= 600 and annual income >= 20,000), persists the application, and automatically issues an inactive virtual credit card if approved."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Credit card application details",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ApplicationRequest.class),
                    examples = @ExampleObject(
                            name = "Standard Eligible Application",
                            value = """
                                    {
                                      "applicantName": "Rahul Kumar",
                                      "email": "rahul@example.com",
                                      "nationalId": "123456789012",
                                      "annualIncome": 65000,
                                      "creditScore": 720
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Application processed and persisted (either APPROVED with issued virtual card or REJECTED with reason)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Approved Application",
                                            value = """
                                                    {
                                                      "success": true,
                                                      "message": "Application approved and virtual card generated successfully.",
                                                      "data": {
                                                        "applicationId": 1,
                                                        "applicantName": "Rahul Kumar",
                                                        "status": "APPROVED",
                                                        "card": {
                                                          "cardId": 1,
                                                          "cardNumber": "4532781290345612",
                                                          "cardTier": "STANDARD",
                                                          "creditLimit": 3000,
                                                          "expiryDate": "2029-12-13",
                                                          "active": false
                                                        }
                                                      },
                                                      "timestamp": "2026-12-13T12:00:00"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "Rejected Application",
                                            value = """
                                                    {
                                                      "success": true,
                                                      "message": "Application rejected.",
                                                      "data": {
                                                        "applicationId": 2,
                                                        "applicantName": "Rahul Kumar",
                                                        "status": "REJECTED",
                                                        "rejectionReason": "Credit score is below the minimum required score of 600."
                                                      },
                                                      "timestamp": "2026-12-13T12:00:00"
                                                    }
                                                    """
                                    )
                            }
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request payload or validation constraint violation",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "message": "Validation failed: creditScore: Credit score must be at least 300.",
                                              "data": null,
                                              "timestamp": "2026-12-13T12:00:00"
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Duplicate approved application for the provided national ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "message": "An approved credit card application already exists for this national ID.",
                                              "data": null,
                                              "timestamp": "2026-12-13T12:00:00"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<ApiResponse<ApplicationResponse>> submitApplication(
            @Valid @RequestBody ApplicationRequest request
    ) {
        ApplicationResponse response = applicationService.submitApplication(request);
        String message = response.getStatus() == ApplicationStatus.APPROVED
                ? "Application approved and virtual card generated successfully."
                : "Application rejected.";
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(message, response));
    }
}
