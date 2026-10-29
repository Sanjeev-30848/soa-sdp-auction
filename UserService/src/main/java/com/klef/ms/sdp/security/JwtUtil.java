package com.klef.ms.sdp.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil 
{
    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.expiration}")
    private long expiration;


<<<<<<< HEAD
    // =========================
    // Generate JWT
    // =========================
    public String generateToken(UserDetails userDetails) 
    {
=======
    public String generateToken(UserDetails userDetails, Long uid) {
>>>>>>> 36248d3df41cf2df98514e05e15502fe4efdf8f7

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("role", role)
//                .claim("password", userDetails.getPassword())
                .claim("id", uid)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + 300000000)
                )
                .id(java.util.UUID.randomUUID().toString())
                .signWith(getSigningKey())
                .compact();
    }


    // =========================
    // Extract username/email


    public String extractUsername(String token) {

        return getClaims(token)
                .getSubject();
    }
    
    public Long extractUesrId(String token) {
    	return getClaims(token).get("id",Number.class).longValue();
    }

    // =========================
    // Validate JWT
    // =========================

    public boolean validateToken( String token, UserDetails userDetails) {

        String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }


    // =========================
    // Check expiration
    // =========================

    private boolean isTokenExpired(String token) {

        return getClaims(token)
                .getExpiration()
                .before(new Date());
    }


    // =========================
    // Extract claims
    // =========================

    private Claims getClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    // =========================
    // Create signing key
    // =========================

    private SecretKey getSigningKey() {

        return Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );
    }
}