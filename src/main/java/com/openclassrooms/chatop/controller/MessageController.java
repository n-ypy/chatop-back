package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.config.OpenApiConfig;
import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.dto.MessageResponse;
import com.openclassrooms.chatop.service.MessageService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "Contact the owner of a rental")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class MessageController {

    private final MessageService messageService;

    /**
     * Enregistre un message adressé au propriétaire d'une location.
     *
     * @param jwt     token de l'utilisateur connecté, qui doit être l'auteur du message
     * @param request location concernée, auteur et contenu du message
     * @return un message de confirmation ; 403 si l'auteur n'est pas l'utilisateur connecté,
     *         404 si la location ou l'auteur n'existe pas
     */
    @PostMapping
    @Operation(summary = "Send a message about a rental",
            description = "The author (user_id) must be the user identified by the JWT.")
    @ApiResponse(responseCode = "200", description = "Message saved")
    @ApiResponse(responseCode = "400", description = "Missing or invalid field",
            content = @Content(examples = @ExampleObject("{}")))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    @ApiResponse(responseCode = "403", description = "user_id is not the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Unknown rental or user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public MessageResponse send(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MessageRequest request) {
        messageService.send(jwt.getSubject(), request);
        return new MessageResponse("Message send with success");
    }
}
