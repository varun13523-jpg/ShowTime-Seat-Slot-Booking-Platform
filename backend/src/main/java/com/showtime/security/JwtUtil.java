package com.showtime.security;

import com.showtime.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.exp-ms}") long expMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expMs = expMs;
    }

    public String generate(User u) {
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(String.valueOf(u.getId())).claim("role", u.getRole()).claim("email", u.getEmail())
                .issuedAt(new Date(now)).expiration(new Date(now + expMs)).signWith(key).compact();
    }

    /** Throws JwtException if signature is bad or token expired. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
