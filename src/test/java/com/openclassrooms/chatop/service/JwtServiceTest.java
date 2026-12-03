package com.openclassrooms.chatop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.openclassrooms.chatop.config.JwtConfig;
import com.openclassrooms.chatop.config.JwtProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class JwtServiceTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef";

    private final JwtConfig config = new JwtConfig();
    private final JwtProperties properties = new JwtProperties(SECRET, Duration.ofHours(1));
    private final SecretKey key = config.jwtSecretKey(properties);
    private final JwtDecoder decoder = config.jwtDecoder(key);

    @Test
    void generatedTokenCarriesSubjectAndExpiration() {
        Clock clock = Clock.fixed(Instant.now(), ZoneOffset.UTC);
        JwtService service = new JwtService(config.jwtEncoder(key), properties, clock);

        Jwt jwt = decoder.decode(service.generateToken("test@test.com"));

        assertThat(jwt.getSubject()).isEqualTo("test@test.com");
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now().plus(Duration.ofMinutes(59)));
    }

    @Test
    void expiredTokenIsRejected() {
        Clock past = Clock.fixed(Instant.now().minus(Duration.ofDays(1)), ZoneOffset.UTC);
        JwtService service = new JwtService(config.jwtEncoder(key), properties, past);

        String token = service.generateToken("test@test.com");

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }
}
