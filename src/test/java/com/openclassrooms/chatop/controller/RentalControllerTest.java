package com.openclassrooms.chatop.controller;

import static com.openclassrooms.chatop.support.RentalFixtures.owner;
import static com.openclassrooms.chatop.support.RentalFixtures.rental;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.service.RentalService;
import com.openclassrooms.chatop.support.ImportApiSecurity;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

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

    @Test
    void createReturnsTheMockoonMessageAndPassesTheFormToTheService() throws Exception {
        mockMvc.perform(rentalForm("dream house", "24", "30", "Lorem ipsum", picture())
                        .with(jwt().jwt(token -> token.subject("owner1@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Rental created !"));

        ArgumentCaptor<RentalRequest> request = ArgumentCaptor.forClass(RentalRequest.class);
        verify(rentalService).create(eq("owner1@test.com"), request.capture(), any());
        assertThat(request.getValue()).isEqualTo(
                new RentalRequest("dream house", BigDecimal.valueOf(24), BigDecimal.valueOf(30), "Lorem ipsum"));
    }

    @Test
    void createRejectsMissingName() throws Exception {
        mockMvc.perform(rentalForm(null, "24", "30", "Lorem ipsum", picture()).with(jwt()))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
        verify(rentalService, never()).create(any(), any(), any());
    }

    @Test
    void createRejectsNonPositivePrice() throws Exception {
        mockMvc.perform(rentalForm("dream house", "24", "-5", "Lorem ipsum", picture()).with(jwt()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRejectsNonNumericSurface() throws Exception {
        mockMvc.perform(rentalForm("dream house", "big", "30", "Lorem ipsum", picture()).with(jwt()))
                .andExpect(status().isBadRequest());
        verify(rentalService, never()).create(any(), any(), any());
    }

    @Test
    void createRejectsDecimalPriceBecauseTheDatabaseStoresIntegers() throws Exception {
        mockMvc.perform(rentalForm("dream house", "24", "30.5", "Lorem ipsum", picture()).with(jwt()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRejectsInvalidPicture() throws Exception {
        doThrow(new InvalidImageException("Picture is required")).when(rentalService)
                .create(any(), any(), isNull());

        mockMvc.perform(rentalForm("dream house", "24", "30", "Lorem ipsum", null).with(jwt()))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
    }

    @Test
    void createRequiresToken() throws Exception {
        mockMvc.perform(rentalForm("dream house", "24", "30", "Lorem ipsum", picture()))
                .andExpect(status().isUnauthorized());
        verify(rentalService, never()).create(any(), any(), any());
    }

    private static MockMultipartFile picture() {
        return new MockMultipartFile("picture", "house.png", "image/png", new byte[] {1, 2, 3});
    }

    private static MockMultipartHttpServletRequestBuilder rentalForm(String name, String surface, String price,
            String description, MockMultipartFile picture) {
        MockMultipartHttpServletRequestBuilder form = multipart("/api/rentals");
        if (name != null) {
            form.param("name", name);
        }
        form.param("surface", surface).param("price", price).param("description", description);
        if (picture != null) {
            form.file(picture);
        }
        return form;
    }

    @Test
    void updateReturnsTheMockoonMessageAndPassesTheFormToTheService() throws Exception {
        mockMvc.perform(updateForm(1, "dream house", "24", "30", "Lorem ipsum")
                        .with(jwt().jwt(token -> token.subject("owner1@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Rental updated !"));

        verify(rentalService).update(1, "owner1@test.com",
                new RentalRequest("dream house", BigDecimal.valueOf(24), BigDecimal.valueOf(30), "Lorem ipsum"));
    }

    @Test
    void updateReturns404ForUnknownRental() throws Exception {
        doThrow(new ResourceNotFoundException("Rental", 99)).when(rentalService).update(eq(99), any(), any());

        mockMvc.perform(updateForm(99, "dream house", "24", "30", "Lorem ipsum").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rental 99 not found"));
    }

    @Test
    void updateReturns403WhenTheUserIsNotTheOwner() throws Exception {
        doThrow(new ForbiddenException("Only the owner can modify this rental")).when(rentalService)
                .update(eq(1), eq("other@test.com"), any());

        mockMvc.perform(updateForm(1, "dream house", "24", "30", "Lorem ipsum")
                        .with(jwt().jwt(token -> token.subject("other@test.com"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Only the owner can modify this rental"));
    }

    @Test
    void updateRejectsInvalidFields() throws Exception {
        mockMvc.perform(updateForm(1, "", "24", "30", "Lorem ipsum").with(jwt()))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{}"));
        verify(rentalService, never()).update(any(), any(), any());
    }

    @Test
    void updateRequiresToken() throws Exception {
        mockMvc.perform(updateForm(1, "dream house", "24", "30", "Lorem ipsum"))
                .andExpect(status().isUnauthorized());
    }

    private static MockMultipartHttpServletRequestBuilder updateForm(int id, String name, String surface,
            String price, String description) {
        MockMultipartHttpServletRequestBuilder form = multipart("/api/rentals/" + id);
        form.with(request -> {
            request.setMethod("PUT");
            return request;
        });
        form.param("name", name).param("surface", surface).param("price", price).param("description", description);
        return form;
    }
}
