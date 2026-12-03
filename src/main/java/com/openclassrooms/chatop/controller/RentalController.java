package com.openclassrooms.chatop.controller;

import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.dto.RentalsResponse;
import com.openclassrooms.chatop.service.RentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
