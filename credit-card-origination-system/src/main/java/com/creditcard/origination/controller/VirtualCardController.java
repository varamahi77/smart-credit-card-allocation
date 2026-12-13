package com.creditcard.origination.controller;

import com.creditcard.origination.dto.ApiResponse;
import com.creditcard.origination.dto.CardActivationRequest;
import com.creditcard.origination.dto.VirtualCardResponse;
import com.creditcard.origination.service.VirtualCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "Virtual Cards", description = "Endpoints for activating issued virtual credit cards")
public class VirtualCardController {

    private final VirtualCardService virtualCardService;

    public VirtualCardController(VirtualCardService virtualCardService) {
        this.virtualCardService = virtualCardService;
    }

    @PostMapping(value = "/{cardId}/activate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Activate a virtual credit card",
            description = "Activates an inactive virtual credit card by validating a 4-digit numeric PIN, hashing it with BCrypt, storing only the hash, and setting the card status to active."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Four-digit numeric PIN for card activation",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = CardActivationRequest.class),
                    examples = @ExampleObject(
                            name = "Valid PIN Activation",
                            value = """
                                    {
                                      "pin": "1234"
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Virtual card activated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": true,
                                              "message": "Virtual card activated successfully.",
                                              "data": {
                                                "cardId": 1,
                                                "cardNumber": "4532781290345612",
                                                "cardTier": "STANDARD",
                                                "creditLimit": 3000,
                                                "expiryDate": "2029-12-13",
                                                "active": true
                                              },
                                              "timestamp": "2026-12-13T12:05:00"
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid PIN format (must be exactly 4 numeric digits)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "message": "Validation failed: pin: PIN must be exactly 4 digits.",
                                              "data": null,
                                              "timestamp": "2026-12-13T12:05:00"
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Virtual card not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "message": "Virtual card not found with ID: 99",
                                              "data": null,
                                              "timestamp": "2026-12-13T12:05:00"
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Virtual card is already active",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "message": "Virtual card is already active.",
                                              "data": null,
                                              "timestamp": "2026-12-13T12:05:00"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<ApiResponse<VirtualCardResponse>> activateCard(
            @Parameter(description = "ID of the virtual card to activate", example = "1", required = true)
            @PathVariable Long cardId,
            @Valid @RequestBody CardActivationRequest request
    ) {
        VirtualCardResponse response = virtualCardService.activateCard(cardId, request.getPin());
        return ResponseEntity.ok(ApiResponse.success("Virtual card activated successfully.", response));
    }
}
