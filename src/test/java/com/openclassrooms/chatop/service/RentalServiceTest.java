package com.openclassrooms.chatop.service;

import static com.openclassrooms.chatop.support.RentalFixtures.owner;
import static com.openclassrooms.chatop.support.RentalFixtures.rental;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.entity.Rental;
import com.openclassrooms.chatop.entity.User;
import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.exception.InvalidImageException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.repository.RentalRepository;
import com.openclassrooms.chatop.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    private static final RentalRequest REQUEST =
            new RentalRequest("dream house", BigDecimal.valueOf(24), BigDecimal.valueOf(30), "Lorem ipsum");
    private static final MockMultipartFile PICTURE =
            new MockMultipartFile("picture", "house.png", "image/png", new byte[] {1});

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FileStorageService fileStorageService;

    private RentalService rentalService;

    @BeforeEach
    void setUp() {
        rentalService = new RentalService(rentalRepository, userRepository, fileStorageService, new RentalMapper());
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

    @Test
    void createSavesTheRentalForTheAuthenticatedOwner() {
        User owner = owner(1);
        when(userRepository.findByEmail("owner1@test.com")).thenReturn(Optional.of(owner));
        when(fileStorageService.store(PICTURE)).thenReturn("http://localhost:3001/uploads/a.png");

        rentalService.create("owner1@test.com", REQUEST, PICTURE);

        ArgumentCaptor<Rental> saved = ArgumentCaptor.forClass(Rental.class);
        verify(rentalRepository).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("dream house");
        assertThat(saved.getValue().getSurface()).isEqualTo(BigDecimal.valueOf(24));
        assertThat(saved.getValue().getPrice()).isEqualTo(BigDecimal.valueOf(30));
        assertThat(saved.getValue().getDescription()).isEqualTo("Lorem ipsum");
        assertThat(saved.getValue().getPicture()).isEqualTo("http://localhost:3001/uploads/a.png");
        assertThat(saved.getValue().getOwner()).isSameAs(owner);
    }

    @Test
    void createRejectsUnknownOwnerWithoutStoringThePicture() {
        when(userRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.create("ghost@test.com", REQUEST, PICTURE))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(fileStorageService, never()).store(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void createDoesNotSaveWhenThePictureIsInvalid() {
        when(userRepository.findByEmail("owner1@test.com")).thenReturn(Optional.of(owner(1)));
        when(fileStorageService.store(null)).thenThrow(new InvalidImageException("Picture is required"));

        assertThatThrownBy(() -> rentalService.create("owner1@test.com", REQUEST, null))
                .isInstanceOf(InvalidImageException.class);
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void updateChangesTheEditableFieldsAndKeepsPictureAndOwner() {
        Rental rental = rental(1, owner(1));
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental));

        rentalService.update(1, "owner1@test.com",
                new RentalRequest("new name", BigDecimal.valueOf(50), BigDecimal.valueOf(60), "new"));

        assertThat(rental.getName()).isEqualTo("new name");
        assertThat(rental.getSurface()).isEqualTo(BigDecimal.valueOf(50));
        assertThat(rental.getPrice()).isEqualTo(BigDecimal.valueOf(60));
        assertThat(rental.getDescription()).isEqualTo("new");
        assertThat(rental.getPicture()).isEqualTo("https://example.com/house.jpg");
        assertThat(rental.getOwner().getId()).isEqualTo(1);
    }

    @Test
    void updateRejectsUnknownRental() {
        when(rentalRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.update(99, "owner1@test.com", REQUEST))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateRejectsAnotherUserThanTheOwner() {
        Rental rental = rental(1, owner(1));
        when(rentalRepository.findById(1)).thenReturn(Optional.of(rental));

        assertThatThrownBy(() -> rentalService.update(1, "owner2@test.com", REQUEST))
                .isInstanceOf(ForbiddenException.class);
        assertThat(rental.getName()).isEqualTo("test house 1");
    }
}
