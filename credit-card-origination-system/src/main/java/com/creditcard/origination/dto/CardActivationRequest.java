package com.creditcard.origination.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Virtual card activation request payload")
public class CardActivationRequest {

    @Schema(description = "Four-digit numeric PIN for activating the virtual card", example = "1234", pattern = "^\\d{4}$", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "PIN is required.")
    @Pattern(regexp = "^\\d{4}$", message = "PIN must be exactly 4 digits.")
    private String pin;

    public CardActivationRequest() {
    }

    public CardActivationRequest(String pin) {
        this.pin = pin;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }
}
