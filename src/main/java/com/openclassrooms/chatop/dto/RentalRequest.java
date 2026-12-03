package com.openclassrooms.chatop.dto;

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
        @NotBlank @Size(max = 255) String name,
        @NotNull @Positive @Digits(integer = 10, fraction = 0) BigDecimal surface,
        @NotNull @Positive @Digits(integer = 10, fraction = 0) BigDecimal price,
        @NotBlank @Size(max = 2000) String description) {
}
