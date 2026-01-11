package com.bill_app.utility;

import com.bill_app.user.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtUtil {

    // Must be at least 32 chars for HS256
    private static final String SECRET_KEY_STRING = "u4Z7f8Kp2sV3xY6d9aG1mB4qT0wR8cL5";
    private final SecretKey SECRET_KEY;
    private final long EXPIRATION = 1000 * 60 * 60 * 10; // 10 hours

    public JwtUtil() {
        SECRET_KEY = Keys.hmacShaKeyFor(SECRET_KEY_STRING.getBytes());
    }

    // Generate token using username/email and role
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .claim("role", role)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract username/email from token
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    // Validate token against a User entity
    public boolean validateToken(String token, User user) {
        return extractUsername(token).equals(user.getUsername()) && !isTokenExpired(token);
    }

    // Check if token is expired
    private boolean isTokenExpired(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    // Parse claims safely
    private Claims parseClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            // Token invalid
            throw new RuntimeException("Invalid JWT token", e);
        }
    }
}
