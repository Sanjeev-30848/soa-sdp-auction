package com.klef.ms.sdp.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Configuration
public class JwtUtil {

	@Value("${jwt.secret}")
	private String secret;
	
	public String userName(String token) {
		  System.out.println("========== JWT UTIL ==========");
	        System.out.println("Extracting username from JWT...");
	        String username = getClaims(token).getSubject();
	        System.out.println("Username extracted: " + username);
	        return username ; 
	}
	
	public Long extractId(String token) {
		 System.out.println("Extracting ID from JWT...");
		 Number id = getClaims(token).get("id",Number.class);
	     if (id == null) {
	            System.out.println("User ID not found in JWT!");
	            return null;
	        }
	     Long userId = id.longValue();
	     
	      System.out.println("User ID extracted: " + userId);

	        return userId;
	     
	}
	
	public String extractRole(String token) {
        System.out.println("Extracting User Role ...");
        String role = getClaims(token).get("role",String.class);
        
        System.out.println("Role extracted: " + role);

        return role;

	}
	
	public boolean validateToken(String token) {
		try {
			   System.out.println("========== VALIDATING JWT ==========");
			   Claims claims = getClaims(token);
			   System.out.println("JWT signature is valid.");
			   System.out.println("Subject : " + claims.getSubject());
	            System.out.println("User ID : " + claims.get("id"));
	            System.out.println("Role    : " + claims.get("role"));
	            System.out.println("Issued  : " + claims.getIssuedAt());
	            System.out.println("Expires : " + claims.getExpiration());
	            	if(claims.getExpiration().before(new Date())) {
	            		System.out.println("Jwt expired");
	            		return false ;
	            	}
	            	System.out.println("JWT IS VALID.");

	                return true;
	                
		
	}catch (Exception e) {
		System.out.println("JWT VALIDATION FAILED!");
        System.out.println("Reason: " + e.getMessage());

        return false;
	}
	}
	
	private Claims getClaims(String token) {
        System.out.println("Parsing JWT using secret key...");
        	return Jwts.parser()
        			.verifyWith(getSignInKey())
        			.build()
        			.parseSignedClaims(token)
        			.getPayload();
	}
	private SecretKey getSignInKey() {
	    System.out.println("Creating signing key...");
		return Keys.hmacShaKeyFor(
				secret.getBytes(StandardCharsets.UTF_8)
				);
	}
}
