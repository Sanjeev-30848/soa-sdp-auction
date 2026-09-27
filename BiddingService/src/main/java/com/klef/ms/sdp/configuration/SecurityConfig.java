package com.klef.ms.sdp.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.klef.ms.sdp.security.JwtFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtfilter;


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        System.out.println(
                "Creating Auction Service SecurityFilterChain..."
        );


        http

            // Disable CSRF
            .csrf(csrf -> csrf.disable())


            // Disable default login page
            .formLogin(form -> form.disable())


            // JWT based authentication is stateless
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )


            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers(
                    "/auction/test",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/actuator/**"
                ).permitAll()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )


            // Put our JWT filter before
            // UsernamePasswordAuthenticationFilter
            .addFilterBefore(
                jwtfilter,
                UsernamePasswordAuthenticationFilter.class
            );


        System.out.println(
                "Auction Service SecurityFilterChain created."
        );


        return http.build();
    }
}