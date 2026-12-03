package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MessageRequest(
        @Schema(example = "1") @NotNull Integer rentalId,
        @Schema(example = "1") @NotNull Integer userId,
        @Schema(example = "Hello, is this rental available in July?") @NotBlank @Size(max = 2000) String message) {
}
