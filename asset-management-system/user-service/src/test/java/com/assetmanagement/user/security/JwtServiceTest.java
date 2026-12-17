package com.assetmanagement.user.security;

import com.assetmanagement.user.Enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "ki1HSBuME96S6mXQCSX//lfyfPK0/R0OJWHXAGQNOoQ=";
    private final JwtService jwtService = new JwtService(SECRET, 3_600_000L);
    private final UserPrincipal principal = UserPrincipal.fromToken(42L, "ada@example.com", Role.EMPLOYEE);

    @Test
    void generatedTokenCarriesIdentityAndRole() {
        Claims claims = jwtService.parse(jwtService.generateToken(principal));

        assertEquals("ada@example.com", claims.getSubject());
        assertEquals(42L, ((Number) claims.get("userId")).longValue());
        assertEquals("EMPLOYEE", claims.get("role", String.class));
    }

    @Test
    void expiredTokenIsRejected() throws InterruptedException {
        JwtService shortLived = new JwtService(SECRET, 1L);
        String token = shortLived.generateToken(principal);
        Thread.sleep(20);

        assertThrows(ExpiredJwtException.class, () -> shortLived.parse(token));
    }

    @Test
    void tamperedSignatureIsRejected() {
        String token = jwtService.generateToken(principal);
        String tampered = token.substring(0, token.length() - 4) + "abcd";

        assertThrows(JwtException.class, () -> jwtService.parse(tampered));
    }

    @Test
    void malformedTokenIsRejected() {
        assertThrows(MalformedJwtException.class, () -> jwtService.parse("not-a-jwt"));
    }

    @Test
    void secretShorterThan256BitsFailsFast() {
        assertThrows(IllegalStateException.class, () -> new JwtService("too-short", 1000L));
    }
}