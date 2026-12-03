package com.openclassrooms.chatop.controller;

import static com.openclassrooms.chatop.support.RentalFixtures.owner;
import static com.openclassrooms.chatop.support.RentalFixtures.rental;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.service.RentalService;
import com.openclassrooms.chatop.support.ImportApiSecurity;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RentalController.class)
@ImportApiSecurity
class RentalControllerTest {

    private final RentalMapper mapper = new RentalMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RentalService rentalService;

    @Test
    void findAllReturnsRentalsInTheMockoonFormat() throws Exception {
        when(rentalService.findAll()).thenReturn(List.of(mapper.toResponse(rental(1, owner(1)))));

        mockMvc.perform(get("/api/rentals").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rentals.length()").value(1))
                .andExpect(jsonPath("$.rentals[0].id").value(1))
                .andExpect(jsonPath("$.rentals[0].name").value("test house 1"))
                .andExpect(jsonPath("$.rentals[0].surface").value(432))
                .andExpect(jsonPath("$.rentals[0].price").value(300))
                .andExpect(jsonPath("$.rentals[0].picture").value("https://example.com/house.jpg"))
                .andExpect(jsonPath("$.rentals[0].description").value("Lorem ipsum"))
                .andExpect(jsonPath("$.rentals[0].owner_id").value(1))
                .andExpect(jsonPath("$.rentals[0].created_at").value("2012/12/02"))
                .andExpect(jsonPath("$.rentals[0].updated_at").value("2014/12/02"));
    }

    @Test
    void findAllReturnsEmptyListWhenThereIsNoRental() throws Exception {
        when(rentalService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/rentals").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rentals").isEmpty());
    }

    @Test
    void findAllRequiresToken() throws Exception {
        mockMvc.perform(get("/api/rentals")).andExpect(status().isUnauthorized());
    }

    @Test
    void findByIdReturnsTheRental() throws Exception {
        when(rentalService.findById(1)).thenReturn(mapper.toResponse(rental(1, owner(1))));

        mockMvc.perform(get("/api/rentals/1").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("test house 1"))
                .andExpect(jsonPath("$.picture").value("https://example.com/house.jpg"))
                .andExpect(jsonPath("$.owner_id").value(1));
    }

    @Test
    void findByIdReturns404ForUnknownRental() throws Exception {
        when(rentalService.findById(99)).thenThrow(new ResourceNotFoundException("Rental", 99));

        mockMvc.perform(get("/api/rentals/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rental 99 not found"));
    }

    @Test
    void findByIdRequiresToken() throws Exception {
        mockMvc.perform(get("/api/rentals/1")).andExpect(status().isUnauthorized());
    }
}
