package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.mapper.RentalMapper;
import com.openclassrooms.chatop.repository.RentalRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentalService {

    private final RentalRepository rentalRepository;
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
}
