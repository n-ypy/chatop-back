package com.openclassrooms.chatop.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Forme du formulaire multipart de création d'une location, utilisée uniquement pour la documentation Swagger :
 * les champs de {@link RentalRequest} plus le fichier image.
 */
@Schema(allOf = RentalRequest.class)
public record RentalCreationForm(
        @Schema(description = "Picture of the rental (JPEG, PNG, GIF or WebP, 5 MB at most)",
                type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED) String picture) {
}
