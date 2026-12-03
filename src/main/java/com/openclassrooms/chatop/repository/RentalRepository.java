package com.openclassrooms.chatop.repository;

import com.openclassrooms.chatop.entity.Rental;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Integer> {

    List<Rental> findAllByOrderByIdAsc();
}
