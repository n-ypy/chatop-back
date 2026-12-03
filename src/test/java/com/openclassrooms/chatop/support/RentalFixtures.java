package com.openclassrooms.chatop.support;

import com.openclassrooms.chatop.entity.Rental;
import com.openclassrooms.chatop.entity.User;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class RentalFixtures {

    private RentalFixtures() {
    }

    public static User owner(int id) {
        User owner = new User();
        owner.setId(id);
        owner.setEmail("owner" + id + "@test.com");
        owner.setName("Owner " + id);
        return owner;
    }

    public static Rental rental(int id, User owner) {
        Rental rental = new Rental();
        rental.setId(id);
        rental.setName("test house " + id);
        rental.setSurface(BigDecimal.valueOf(432));
        rental.setPrice(BigDecimal.valueOf(300));
        rental.setPicture("https://example.com/house.jpg");
        rental.setDescription("Lorem ipsum");
        rental.setOwner(owner);
        rental.setCreatedAt(LocalDateTime.of(2012, 12, 2, 10, 0));
        rental.setUpdatedAt(LocalDateTime.of(2014, 12, 2, 10, 0));
        return rental;
    }
}
