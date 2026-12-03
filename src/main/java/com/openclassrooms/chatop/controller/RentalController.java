package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.MessageResponse;
import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.service.RentalService;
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
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    public RentalsResponse findAll() {
        return new RentalsResponse(rentalService.findAll());
    }

    @GetMapping("/{id}")
    public RentalResponse findById(@PathVariable Integer id) {
        return rentalService.findById(id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute RentalRequest request,
            @RequestParam(required = false) MultipartFile picture) {
        rentalService.create(jwt.getSubject(), request, picture);
        return new MessageResponse("Rental created !");
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id,
            @Valid @ModelAttribute RentalRequest request) {
        rentalService.update(id, jwt.getSubject(), request);
        return new MessageResponse("Rental updated !");
    }
}
