package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "user@example.com") String email,
        @Schema(example = "my-password") String password) {
}
