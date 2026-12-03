package com.openclassrooms.chatop.mapper;

import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.entity.Rental;
import org.springframework.stereotype.Component;

@Component
public class RentalMapper {

    public RentalResponse toResponse(Rental rental) {
        return new RentalResponse(rental.getId(), rental.getName(), rental.getSurface(), rental.getPrice(),
                rental.getPicture(), rental.getDescription(), rental.getOwner().getId(), rental.getCreatedAt(),
                rental.getUpdatedAt());
    }
}
