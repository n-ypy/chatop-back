package com.openclassrooms.chatop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 255) String name,
        // BCrypt ne prend en compte que les 72 premiers octets du mot de passe
        @NotBlank @Size(max = 72) String password) {
}
