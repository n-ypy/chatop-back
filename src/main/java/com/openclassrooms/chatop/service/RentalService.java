package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.entity.Rental;
import com.openclassrooms.chatop.entity.User;
import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.InvalidCredentialsException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.repository.RentalRepository;
import com.openclassrooms.chatop.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final RentalMapper rentalMapper;

    public List<RentalResponse> findAll() {
        return rentalRepository.findAllByOrderByIdAsc().stream()
                .map(rentalMapper::toResponse)
                .toList();
    }

    public RentalResponse findById(Integer id) {
        return rentalRepository.findById(id)
                .map(rentalMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Rental", id));
    }

    /**
     * Crée une location dont le propriétaire est l'utilisateur identifié par l'e-mail du JWT.
     */
    @Transactional
    public void create(String ownerEmail, RentalRequest request, MultipartFile picture) {
        User owner = userRepository.findByEmail(ownerEmail).orElseThrow(InvalidCredentialsException::new);
        String pictureUrl = fileStorageService.store(picture);
        rentalRepository.save(rentalMapper.toEntity(request, owner, pictureUrl));
    }

    /**
     * Met à jour les champs texte d'une location, réservée à son propriétaire. La photo n'est pas modifiable.
     */
    @Transactional
    public void update(Integer id, String requesterEmail, RentalRequest request) {
        Rental rental = rentalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rental", id));
        if (!rental.getOwner().getEmail().equals(requesterEmail)) {
            throw new ForbiddenException("Only the owner can modify this rental");
        }
        rentalMapper.updateEntity(request, rental);
    }
}
