package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RentalResponse(
        Integer id,
        String name,
        BigDecimal surface,
        BigDecimal price,
        String picture,
        String description,
        @JsonProperty("owner_id") Integer ownerId,
        @JsonProperty("created_at") @JsonFormat(pattern = DateFormats.DATE) LocalDateTime createdAt,
        @JsonProperty("updated_at") @JsonFormat(pattern = DateFormats.DATE) LocalDateTime updatedAt) {
}
