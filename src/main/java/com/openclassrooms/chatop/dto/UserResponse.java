package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record UserResponse(
        Integer id,
        String name,
        String email,
        @JsonProperty("created_at") @JsonFormat(pattern = DateFormats.DATE) LocalDateTime createdAt,
        @JsonProperty("updated_at") @JsonFormat(pattern = DateFormats.DATE) LocalDateTime updatedAt) {
}
