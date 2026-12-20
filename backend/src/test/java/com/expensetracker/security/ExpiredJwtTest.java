
package com.expensetracker.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
class ExpiredJwtTest {

    @Autowired
    private JwtService jwtService;

    private static final String SECRET =
            "ThisIsASecretKeyForJwtTesting12345678901234567890";

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Test
    void expiredTokenShouldBeRejected() {

        String expiredToken = Jwts.builder()
                .subject("test@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 7200000))
                .expiration(new Date(System.currentTimeMillis() - 3600000))
                .signWith(getSigningKey())
                .compact();

        assertThrows(
                Exception.class,
                () -> jwtService.extractEmail(expiredToken)
        );
    }

    @Test
    void validTokenShouldNotBeRejected() {

        String validToken = jwtService.generateToken("test@example.com");

        assertDoesNotThrow(
                () -> jwtService.extractEmail(validToken)
        );
    }

    @Test
    void expiredTokenShouldNotBeValid() {

        String expiredToken = Jwts.builder()
                .subject("test@example.com")
                .issuedAt(new Date(System.currentTimeMillis() - 7200000))
                .expiration(new Date(System.currentTimeMillis() - 3600000))
                .signWith(getSigningKey())
                .compact();

        assertThrows(
                Exception.class,
                () -> jwtService.isTokenValid(
                        expiredToken,
                        "test@example.com"
                )
        );
    }
}
