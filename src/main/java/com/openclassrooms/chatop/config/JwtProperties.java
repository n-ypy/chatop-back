package com.openclassrooms.chatop.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        // HS256 exige une clé d'au moins 256 bits
        @NotBlank @Size(min = 32) String secret,
        @NotNull Duration expiration) {
}
