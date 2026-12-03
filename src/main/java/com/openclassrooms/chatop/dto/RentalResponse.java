package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RentalResponse(
        Integer id,
        String name,
        BigDecimal surface,
        BigDecimal price,
        String picture,
        String description,
        Integer ownerId,
        @JsonFormat(pattern = DateFormats.DATE) LocalDateTime createdAt,
        @JsonFormat(pattern = DateFormats.DATE) LocalDateTime updatedAt) {
}
