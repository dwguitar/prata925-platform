package com.prata925.infrastructure.security;

import com.prata925.domain.model.Customer;
import com.prata925.infrastructure.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

    private final SecretKey key;
    private final long accessExpirationMinutes;

    public JwtService(SecurityProperties properties) {
        String secret = properties.jwtSecret();
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.security.jwt.secret must be at least 32 characters");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMinutes = properties.accessExpirationMinutes();
    }

    public String generateAccessToken(Customer customer) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(customer.id().toString())
                .claim("email", customer.email())
                .claim("role", customer.role().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessExpirationMinutes * 60L)))
                .signWith(key)
                .compact();
    }

    public Optional<AuthenticatedUser> parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String subject = claims.getSubject();
            String roleName = claims.get("role", String.class);
            String email = claims.get("email", String.class);
            if (subject == null || roleName == null) {
                return Optional.empty();
            }
            return Optional.of(new AuthenticatedUser(UUID.fromString(subject), email, com.prata925.domain.model.CustomerRole.valueOf(roleName)));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}
