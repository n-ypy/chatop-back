package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Champs texte du formulaire de création et de modification d'une location.
 * La base stocke la surface et le prix comme des entiers (NUMERIC sans décimales).
 */
public record RentalRequest(
        @Schema(example = "Dream house") @NotBlank @Size(max = 255) String name,
        @Schema(description = "Surface in m2", example = "24")
        @NotNull @Positive @Digits(integer = 10, fraction = 0) BigDecimal surface,
        @Schema(description = "Price per night in euros", example = "30")
        @NotNull @Positive @Digits(integer = 10, fraction = 0) BigDecimal price,
        @Schema(example = "A lovely house near the sea") @NotBlank @Size(max = 2000) String description) {
}
