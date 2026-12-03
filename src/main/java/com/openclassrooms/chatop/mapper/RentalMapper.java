package com.openclassrooms.chatop.mapper;

import com.openclassrooms.chatop.dto.RentalRequest;
import com.openclassrooms.chatop.dto.RentalResponse;
import com.openclassrooms.chatop.entity.Rental;
import com.openclassrooms.chatop.entity.User;
import org.springframework.stereotype.Component;

@Component
public class RentalMapper {

    public RentalResponse toResponse(Rental rental) {
        return new RentalResponse(rental.getId(), rental.getName(), rental.getSurface(), rental.getPrice(),
                rental.getPicture(), rental.getDescription(), rental.getOwner().getId(), rental.getCreatedAt(),
                rental.getUpdatedAt());
    }

    public Rental toEntity(RentalRequest request, User owner, String pictureUrl) {
        Rental rental = new Rental();
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setDescription(request.description());
        rental.setPicture(pictureUrl);
        rental.setOwner(owner);
        return rental;
    }

    public void updateEntity(RentalRequest request, Rental rental) {
        rental.setName(request.name());
        rental.setSurface(request.surface());
        rental.setPrice(request.price());
        rental.setDescription(request.description());
    }
}
