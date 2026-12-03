package com.openclassrooms.chatop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record UserResponse(
        Integer id,
        String name,
        String email,
        @JsonFormat(pattern = DateFormats.DATE) LocalDateTime createdAt,
        @JsonFormat(pattern = DateFormats.DATE) LocalDateTime updatedAt) {
}
