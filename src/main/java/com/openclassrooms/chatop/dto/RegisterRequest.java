package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Schema(example = "test@test.com") @NotBlank @Email @Size(max = 255) String email,
        @Schema(example = "Test TEST") @NotBlank @Size(max = 255) String name,
        // BCrypt ne prend en compte que les 72 premiers octets du mot de passe
        @Schema(example = "test!31") @NotBlank @Size(max = 72) String password) {
}
