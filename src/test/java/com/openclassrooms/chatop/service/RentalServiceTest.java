package com.openclassrooms.chatop.service;

import static com.openclassrooms.chatop.support.RentalFixtures.owner;
import static com.openclassrooms.chatop.support.RentalFixtures.rental;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.repository.RentalRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    private RentalService rentalService;

    @BeforeEach
    void setUp() {
        rentalService = new RentalService(rentalRepository, new RentalMapper());
    }

    @Test
    void findAllMapsEveryRentalWithItsOwnerId() {
        when(rentalRepository.findAllByOrderByIdAsc())
                .thenReturn(List.of(rental(1, owner(1)), rental(2, owner(2))));

        List<RentalResponse> rentals = rentalService.findAll();

        assertThat(rentals).hasSize(2);
        assertThat(rentals.get(0).id()).isEqualTo(1);
        assertThat(rentals.get(0).ownerId()).isEqualTo(1);
        assertThat(rentals.get(1).ownerId()).isEqualTo(2);
        assertThat(rentals.get(0).surface()).isEqualTo(BigDecimal.valueOf(432));
    }

    @Test
    void findAllReturnsEmptyListWhenThereIsNoRental() {
        when(rentalRepository.findAllByOrderByIdAsc()).thenReturn(List.of());

        assertThat(rentalService.findAll()).isEmpty();
    }

    @Test
    void findByIdReturnsTheRental() {
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental(1, owner(1))));

        RentalResponse response = rentalService.findById(1);

        assertThat(response.id()).isEqualTo(1);
        assertThat(response.name()).isEqualTo("test house 1");
        assertThat(response.ownerId()).isEqualTo(1);
    }

    @Test
    void findByIdRejectsUnknownId() {
        when(rentalRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.findById(99)).isInstanceOf(ResourceNotFoundException.class);
    }
}
