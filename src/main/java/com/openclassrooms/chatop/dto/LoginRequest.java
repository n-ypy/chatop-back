package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
public record LoginRequest(@Schema(example = "test@test.com") String email, @Schema(example = "test!31") String password) {
}
