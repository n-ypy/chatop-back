package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MessageRequest(
        @JsonProperty("rental_id") @Schema(example = "1") @NotNull Integer rentalId,
        @JsonProperty("user_id") @Schema(example = "1") @NotNull Integer userId,
        @Schema(example = "Hello, is this rental available in July?") @NotBlank @Size(max = 2000) String message) {
}
