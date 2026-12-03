package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.config.OpenApiConfig;
import com.openclassrooms.chatop.dto.AuthResponse;
import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.LoginRequest;
import com.openclassrooms.chatop.dto.RegisterRequest;
import com.openclassrooms.chatop.dto.UserResponse;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Account creation, login and current user")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    /**
     * Crée un compte utilisateur et ouvre directement une session.
     *
     * @param request nom, e-mail et mot de passe du nouvel utilisateur
     * @return le JWT du nouvel utilisateur ; 400 si un champ est invalide ou si l'e-mail est déjà utilisé
     */
    @PostMapping("/register")
    @Operation(summary = "Create an account", description = "Registers a new user and returns a JWT.")
    @ApiResponse(responseCode = "200", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Missing or invalid field, or email already used",
            content = @Content(examples = @ExampleObject("{}")))
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * Vérifie les identifiants d'un utilisateur et lui délivre un JWT.
     *
     * @param request e-mail et mot de passe
     * @return le JWT de l'utilisateur ; 401 si l'e-mail est inconnu ou le mot de passe incorrect
     */
    @PostMapping("/login")
    @Operation(summary = "Log in", description = "Checks the credentials and returns a JWT valid for 24 hours.")
    @ApiResponse(responseCode = "200", description = "Authenticated")
    @ApiResponse(responseCode = "401", description = "Unknown email or wrong password",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * Retourne l'utilisateur identifié par le JWT de la requête.
     *
     * @param jwt token de l'utilisateur connecté, injecté par Spring Security
     * @return l'utilisateur connecté, sans son mot de passe
     */
    @GetMapping("/me")
    @Operation(summary = "Get the current user", description = "Returns the user identified by the JWT.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "Current user")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrentUser(jwt.getSubject());
    }
}
