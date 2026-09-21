package com.klef.ms.sdp.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.entity.UserRole;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil 
{
    private final String SECRET_KEY =
            "mySecretKeyForSDPMicroservicesProjectJwtAuthentication2026";

    private final long EXPIRATION_TIME = 1000 * 60 * 500;

    private SecretKey getSigningKey() 
    {
        return Keys.hmacShaKeyFor(
                SECRET_KEY.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateToken(User user) 
    {
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("id", user.getId())
                .claim("name", user.getName())
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractEmail(String token) 
    {
        return getClaims(token).getSubject();
    }

    public Long extractUserId(String token) 
    {
        return getClaims(token).get("id", Long.class);
    }

    public UserRole extractRole(String token) 
    {
        String role = getClaims(token).get("role", String.class);
        return UserRole.valueOf(role);
    }

    public boolean isTokenValid(String token) 
    {
        try 
        {
            Claims claims = getClaims(token);

            return claims.getExpiration()
                    .after(new Date());
        } 
        catch (Exception e) 
        {
            return false;
        }
    }

    private Claims getClaims(String token) 
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}