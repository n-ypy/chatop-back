package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.config.OpenApiConfig;
import com.openclassrooms.chatop.dto.ErrorResponse;
import com.openclassrooms.chatop.dto.MessageResponse;
import com.openclassrooms.chatop.dto.RentalCreationForm;
import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
@Tag(name = "Rentals", description = "Rental listing, creation and modification")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    @Operation(summary = "List all rentals")
    @ApiResponse(responseCode = "200", description = "All rentals, ordered by id")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    public RentalsResponse findAll() {
        return new RentalsResponse(rentalService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a rental by id")
    @ApiResponse(responseCode = "200", description = "Rental found")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    @ApiResponse(responseCode = "404", description = "Unknown rental",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public RentalResponse findById(@Parameter(description = "Rental id", example = "1") @PathVariable Integer id) {
        return rentalService.findById(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a rental",
            description = "Multipart form. The authenticated user becomes the owner.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    schema = @Schema(implementation = RentalCreationForm.class))))
    @ApiResponse(responseCode = "200", description = "Rental created")
    @ApiResponse(responseCode = "400", description = "Missing or invalid field, or missing or invalid picture",
            content = @Content(examples = @ExampleObject("{}")))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    public MessageResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute RentalRequest request,
            @RequestParam(required = false) MultipartFile picture) {
        rentalService.create(jwt.getSubject(), request, picture);
        return new MessageResponse("Rental created !");
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a rental",
            description = "Multipart form, reserved to the owner of the rental. The picture cannot be changed.")
    @ApiResponse(responseCode = "200", description = "Rental updated")
    @ApiResponse(responseCode = "400", description = "Missing or invalid field",
            content = @Content(examples = @ExampleObject("{}")))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content)
    @ApiResponse(responseCode = "403", description = "The authenticated user is not the owner",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Unknown rental",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public MessageResponse update(@AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Rental id", example = "1") @PathVariable Integer id,
            @Valid @ModelAttribute RentalRequest request) {
        rentalService.update(id, jwt.getSubject(), request);
        return new MessageResponse("Rental updated !");
    }
}
