package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.config.OpenApiConfig;
import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User lookup")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class UserController {

    private final UserService userService;

    /**
     * Retourne un utilisateur à partir de son identifiant, par exemple pour afficher le nom du propriétaire
     * d'une location.
     *
     * @param id identifiant de l'utilisateur
     * @return l'utilisateur, sans son mot de passe ; 404 s'il n'existe pas
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a user by id", description = "Used to display the name of a rental's owner.")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    @ApiResponse(responseCode = "404", description = "Unknown user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public UserResponse getById(@Parameter(description = "User id", example = "1") @PathVariable Integer id) {
        return userService.getById(id);
    }
}
