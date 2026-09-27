package com.klef.ms.sdp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
		private JwtUtil jwtutil ;
		
	protected void  doFilterInternal( HttpServletRequest request , HttpServletResponse response,
			FilterChain filterchain ) throws ServletException , IOException 
		{
		  System.out.println();
	        System.out.println("========================================");
	        System.out.println("       AUCTION SERVICE JWT FILTER");
	        System.out.println("========================================");	
	        System.out.println("Request Recieved" + request.getMethod()+" "+request.getRequestURI());
	        System.out.println("STEP 1: Reading Authorization header...");
	        String authorization = request.getHeader("Authorization");
	        if (authorization == null) {

	            System.out.println("Authorization header is MISSING!");
	            
	            filterchain.doFilter(request, response);
	            return ;
	        }
	        System.out.println( "Authorization header received.");
	        if(!authorization.startsWith("Bearer ")) {
	        	System.out.println("Auth doesnt starts with bearer");
	        	filterchain.doFilter(request, response);

	            return;
	        }
	        System.out.println( "STEP 2: Bearer token detected") ;
	        String token = authorization.substring(7);
	        System.out.println("Token length: " + token.length());
	        
	        try {
	        	 System.out.println(
	                     "STEP 4: Extracting username..."
	             );

	           

	        	String username = jwtutil.userName(token);
	        	// STEP 5
	        	System.out.println("STEP 5: Validating JWT...");
	        	boolean flag = jwtutil.validateToken(token);
	        	if(!flag) {
	        		  System.out.println("JWT IS INVALID!");
	                  response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	                  return;
	        	}
	        	System.out.println("Jwt toekn validated");
	        	  System.out.println("STEP 6: Extracting user ID...");

	              Long userId =jwtutil.extractId(token);
	              // STEP 7
	              System.out.println(
	                      "STEP 7: Extracting role..."
	              );

	              String role =
	                      jwtutil.extractRole(token);
	              System.out.println();
	              System.out.println("========== JWT INFORMATION ==========");
	              System.out.println("Username : " + username);
	              System.out.println("User ID  : " + userId);
	              System.out.println("Role     : " + role);
	              System.out.println("=====================================");
	              		
	              
	              System.out.println(      "STEP 8: Creating Authentication object...");
	              
	              SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);
	              UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
	            		  username,
	            		  null
	            		  , java.util.List.of(authority));
	              
	              SecurityContextHolder.getContext().setAuthentication(authentication);
	              System.out.println(
	                      "Authentication successfully stored."
	              );
	            		  
	              	
	        }catch (Exception e) {
	        	   System.out.println();
	               System.out.println(
	                       "JWT PROCESSING FAILED!"
	               );
	               
	               System.out.println("Error :"+e.getMessage());
	               response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	               return ;
			}
	        // STEP 10
	        System.out.println(
	                "STEP 10: Continuing request to Controller..."
	        );
	        filterchain.doFilter(request, response);


	        System.out.println(
	                "========== JWT FILTER FINISHED =========="
	        );


	}
	
}
